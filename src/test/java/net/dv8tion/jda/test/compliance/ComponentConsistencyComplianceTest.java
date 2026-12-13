/*
 * Copyright 2015 Austin Keener, Michael Ritter, Florian Spieß, and the JDA contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.dv8tion.jda.test.compliance;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.IComponentUnion;
import net.dv8tion.jda.api.components.replacer.ComponentReplacer;
import net.dv8tion.jda.api.components.replacer.IReplaceable;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

public class ComponentConsistencyComplianceTest {
    @Test
    void testComponentMethodsThatThemselvesAreOverridden() {
        classes()
                .that(areComponents())
                .should(overrideSupertypeMethodsWhichReturnsTheirDeclaringClass())
                .check(SourceSets.getApiClasses());
    }

    private DescribedPredicate<JavaClass> areComponents() {
        return DescribedPredicate.describe("Is a Component", clazz -> clazz.isAssignableTo(Component.class));
    }

    private ArchCondition<JavaClass> overrideSupertypeMethodsWhichReturnsTheirDeclaringClass() {
        return new ArchCondition<>("Overrides supertype methods which returns their declaring class") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                List<JavaMethod> supertypeMethodsReturningDeclClass = getComponentSupertypes(item)
                        // Methods declared by the supertypes
                        .flatMap(c -> c.getMethods().stream())
                        // Only keep root declarations
                        .filter(this::isRootDeclaration)
                        // Methods that return the class they are defined in
                        .filter(m -> m.getRawReturnType()
                                .getFullName()
                                .equals(m.getOwner().getFullName()))
                        .toList();

                // The method may exist but have a diff return type, or it may not be overridden
                for (JavaMethod supertypeMethodReturningDeclClass : supertypeMethodsReturningDeclClass) {
                    Optional<JavaMethod> optDeclaredMethod = item.tryGetMethod(
                            supertypeMethodReturningDeclClass.getName(),
                            getParameterTypeNames(supertypeMethodReturningDeclClass));
                    if (!optDeclaredMethod.isPresent()) {
                        events.add(SimpleConditionEvent.violated(
                                item,
                                item.getFullName() + " does not override "
                                        + supertypeMethodReturningDeclClass.getFullName()));
                        continue;
                    }

                    JavaMethod declaredMethod = optDeclaredMethod.get();
                    if (!declaredMethod
                            .getRawReturnType()
                            .getFullName()
                            .equals(declaredMethod.getOwner().getFullName())) {
                        events.add(SimpleConditionEvent.violated(
                                declaredMethod,
                                declaredMethod.getFullName() + " must override return type with "
                                        + declaredMethod.getOwner().getFullName()));
                    }
                }
            }

            private Stream<JavaClass> getComponentSupertypes(JavaClass clazz) {
                return Stream.concat(clazz.getAllRawSuperclasses().stream(), clazz.getAllRawInterfaces().stream())
                        .filter(c -> c.isAssignableTo(Component.class));
            }

            private String[] getParameterTypeNames(JavaMethod method) {
                return method.getRawParameterTypes().stream()
                        .map(JavaClass::getFullName)
                        .toArray(String[]::new);
            }

            private boolean isRootDeclaration(JavaMethod method) {
                // return true if no supertype has the same method
                return getComponentSupertypes(method.getOwner())
                        .flatMap(c -> c.getMethods().stream())
                        .noneMatch(m -> m.getName().equals(method.getName())
                                && m.getRawParameterTypes().equals(method.getRawParameterTypes()));
            }
        };
    }

    @Test
    void testIReplaceableReplaceIsOverridden() {
        classes()
                .that()
                .areAssignableTo(IReplaceable.class)
                .and()
                .doNotHaveFullyQualifiedName(IReplaceable.class.getName())
                .should(overrideReplaceMethod())
                .check(SourceSets.getApiClasses());
    }

    private ArchCondition<JavaClass> overrideReplaceMethod() {
        return new ArchCondition<>("Override replace method") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                var replaceMethod = item.tryGetMethod("replace", ComponentReplacer.class);
                if (replaceMethod.isEmpty()) {
                    events.add(SimpleConditionEvent.violated(item, item.getName() + ": Missing 'replace' override"));
                } else if (!replaceMethod.get().getRawReturnType().equals(item)) {
                    events.add(SimpleConditionEvent.violated(
                            item, item.getName() + ": 'replace' override should return self"));
                }
            }
        };
    }

    @Test
    void testAllUnionCastsArePresent() {
        classes()
                .that()
                .resideInAPackage("net.dv8tion.jda.api.components..")
                .and()
                .haveSimpleNameEndingWith("Union")
                .and()
                .doNotHaveSimpleName("IComponentUnion")
                .should(implementAllUnionCasts())
                .check(SourceSets.getApiClasses());
    }

    private ArchCondition<JavaClass> implementAllUnionCasts() {
        return new ArchCondition<>("implement all union casts") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                // 'item' is a union type

                // Find all classes implementing the union's parent (e.g. all implementors of ContainerChildComponent)
                var parentName = item.getFullName().replace("Union", "");
                var expectedComponentTypes =
                        SourceSets.getApiClasses().get(parentName).getSubclasses();
                expectedComponentTypes.remove(item);
                // We want to remove components which have subtypes (in the API package), like SelectMenu
                expectedComponentTypes.removeIf(c -> c.getSubclasses().stream()
                        .anyMatch(c2 -> c2.getPackageName().contains(".api.")));

                // Then check all casts are present
                for (JavaClass expectedComponentType : expectedComponentTypes) {
                    var castMethodName = "as" + expectedComponentType.getSimpleName();
                    if (item.tryGetMethod(castMethodName).isEmpty()) {
                        events.add(SimpleConditionEvent.violated(
                                item, item.getFullName() + ": Missing '" + castMethodName + "'"));
                    }
                }
            }
        };
    }

    @Test
    void testAllComponentGettersReturnUnions() {
        // It is intended that this tests all packages, not just components
        methods()
                .that()
                .arePublic()
                .and()
                .doNotHaveModifier(JavaModifier.SYNTHETIC)
                .and(doNotReturnThemselves())
                .should(returnUnionIfCounterPartExists())
                .check(SourceSets.getApiClasses());
    }

    private DescribedPredicate<JavaMethod> doNotReturnThemselves() {
        return DescribedPredicate.describe(
                "do not return themselves", m -> !m.getRawReturnType().equals(m.getOwner()));
    }

    private ArchCondition<JavaMethod> returnUnionIfCounterPartExists() {
        return new ArchCondition<>("return union if counterpart exists") {
            @Override
            public void check(JavaMethod item, ConditionEvents events) {
                var allInvolvedRawTypes = item.getReturnType().getAllInvolvedRawTypes();
                for (JavaClass type : allInvolvedRawTypes) {
                    if (SourceSets.getApiClasses().contain(type.getFullName() + "Union")) {
                        events.add(SimpleConditionEvent.violated(
                                item,
                                "%s: Return type should swap '%s' for '%sUnion'"
                                        .formatted(item.getFullName(), type.getSimpleName(), type.getSimpleName())));
                    }
                }
            }
        };
    }

    // For example, ButtonImpl needs to implement ActionRowChildComponentUnion and SectionAccessoryComponentUnion
    // as Button extends ActionRowChildComponent and SectionAccessoryComponent
    @Test
    void testComponentImplImplementsExpectedUnions() {
        classes()
                .that()
                .resideInAPackage("net.dv8tion.jda.internal.components..")
                .and()
                .areAssignableTo(IComponentUnion.class)
                .should(implementExpectedUnions())
                // We check internal classes, not API
                .check(SourceSets.getAllClasses());
    }

    private ArchCondition<JavaClass> implementExpectedUnions() {
        return new ArchCondition<>("implement expected unions") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                // 'item' is an internal component

                // For all interfaces, check if there exists a Union counterpart in the API,
                // and that it exists in that same list
                var superInterfaces = item.getAllRawInterfaces();
                for (JavaClass superInterface : superInterfaces) {
                    var unionName = superInterface.getFullName() + "Union";
                    if (!SourceSets.getApiClasses().contain(unionName)) {
                        continue;
                    }

                    // A union counterpart exists, make sure the component implements it
                    if (!item.isAssignableTo(unionName)) {
                        events.add(SimpleConditionEvent.violated(
                                item, item.getFullName() + ": Should implement " + unionName));
                    }
                }
            }
        };
    }
}
