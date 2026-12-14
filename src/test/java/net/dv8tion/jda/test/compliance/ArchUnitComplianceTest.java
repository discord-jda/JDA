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
import net.dv8tion.jda.annotations.UnknownNullability;
import net.dv8tion.jda.api.managers.Manager;
import net.dv8tion.jda.api.requests.RestAction;
import net.dv8tion.jda.api.utils.IOBiConsumer;
import net.dv8tion.jda.api.utils.IOFunction;
import org.jetbrains.annotations.Contract;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import javax.annotation.CheckForNull;
import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

public class ArchUnitComplianceTest {
    @Test
    void testMethodsThatReturnRestActionHaveCorrectAnnotations() {
        methods()
                .that()
                .haveRawReturnType(assignableTo(RestAction.class))
                .and()
                .arePublic()
                .should()
                .beAnnotatedWith(CheckReturnValue.class)
                .andShould()
                .beAnnotatedWith(Nonnull.class)
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testMethodsThatReturnCompletableFutureHaveCorrectAnnotations() {
        methods()
                .that()
                .haveRawReturnType(assignableTo(CompletableFuture.class))
                .and()
                .arePublic()
                .should()
                .beAnnotatedWith(CheckReturnValue.class)
                .andShould()
                .beAnnotatedWith(Nonnull.class)
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testMethodsThatReturnObjectShouldHaveNullabilityAnnotations() {
        methods()
                .that()
                .haveRawReturnType(assignableTo(Object.class))
                .and()
                .arePublic()
                .and()
                .doNotHaveName("valueOf")
                .and()
                .doNotHaveName("toString")
                .should()
                .beAnnotatedWith(Nonnull.class)
                .orShould()
                .beAnnotatedWith(Nullable.class)
                .orShould()
                .beAnnotatedWith(Contract.class)
                .orShould()
                .beAnnotatedWith(UnknownNullability.class)
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testMethodsThatAcceptObjectShouldHaveNullabilityAnnotations() {
        methods()
                .that()
                .arePublic()
                .and()
                .doNotHaveName("equals")
                .and()
                .doNotHaveName("valueOf")
                .and()
                .doNotHaveName("accept")
                .and()
                .doNotHaveName("test")
                .and()
                .doNotHaveName("formatTo")
                .and()
                .areNotDeclaredIn(IOFunction.class)
                .and()
                .areNotDeclaredIn(IOBiConsumer.class)
                .should(haveNonPrimitiveParametersAnnotatedWithNullability())
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testMethodsThatReturnPrimitivesShouldNotHaveNullabilityAnnotations() {
        methods()
                .that()
                .haveRawReturnType(describe("primitive", JavaClass::isPrimitive))
                .and()
                .arePublic()
                .should()
                .notBeAnnotatedWith(Nonnull.class)
                .andShould()
                .notBeAnnotatedWith(Nullable.class)
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testRestActionClassesFollowNamePattern() {
        classes()
                .that()
                .areAssignableTo(RestAction.class)
                .and()
                .areNotAssignableTo(Manager.class)
                .and()
                .arePublic()
                .should()
                .haveSimpleNameEndingWith("Action")
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testManagerClassesFollowNamePattern() {
        classes()
                .that()
                .areAssignableTo(Manager.class)
                .and()
                .arePublic()
                .should()
                .haveSimpleNameEndingWith("Manager")
                .check(SourceSets.getApiClasses());
    }

    @Test
    void testInternalClassesAreNotInApiPackage() {
        classes()
                .that()
                .arePublic()
                .and()
                .haveSimpleNameEndingWith("Impl")
                .should()
                .resideOutsideOfPackage("net.dv8tion.jda.api..")
                .allowEmptyShould(true)
                .check(SourceSets.getApiClasses());
    }

    private ArchCondition<JavaMethod> haveNonPrimitiveParametersAnnotatedWithNullability() {
        return new ArchCondition<>("have non-primitive parameters annotated with @Nonnull or @Nullable") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                method.getParameters().stream()
                        .filter(parameter -> !parameter.getRawType().isPrimitive())
                        .filter(parameter -> !parameter.isAnnotatedWith(Nonnull.class)
                                && !parameter.isAnnotatedWith(Nullable.class)
                                && !parameter.isAnnotatedWith(CheckForNull.class))
                        .forEach(parameter -> events.add(SimpleConditionEvent.violated(
                                method, parameter.getDescription() + " is not annotated with @Nonnull or @Nullable")));
            }
        };
    }

    @Test
    void testCheckReturnValueConsistency() {
        methods()
                .that()
                .arePublic()
                .and(areBaseMethod())
                .should(haveCheckReturnValueConsistentWithInheritors())
                .check(SourceSets.getApiClasses());
    }

    private DescribedPredicate<JavaMethod> areBaseMethod() {
        Comparator<JavaClass> hierarchyComparator = (a, b) -> {
            if (a.equals(b)) {
                return 0;
            }

            return a.isAssignableFrom(b.getFullName()) ? -1 : 1;
        };

        return DescribedPredicate.describe("are base method", method -> {
            Set<JavaClass> allSupertypes = method.getOwner().getAllClassesSelfIsAssignableTo();
            return allSupertypes.stream()
                    .sorted(hierarchyComparator)
                    .flatMap(c -> c.getMethods().stream())
                    .filter(m -> matchSignature(m, method))
                    // As the stream is sorted by hierarchy, the first item is the base method
                    .findFirst()
                    // Only keep method if it is the base method
                    .map(method::equals)
                    // The hierarchy includes the original class,
                    // so this never throws unless it can't match itself
                    .orElseThrow();
        });
    }

    private ArchCondition<JavaMethod> haveCheckReturnValueConsistentWithInheritors() {
        return new ArchCondition<>("have @CheckReturnValue consistent with inheritors") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                // method is base method

                // Look at all overrides for inconsistencies, except for methods in RestAction subtypes.
                List<JavaMethod> overrides = method.getOwner().getAllSubclasses().stream()
                        // RestActions have to be excluded for situations like
                        // CommandCreateAction which extends SlashCommandData,
                        // SlashCommandData doesn't need the annotation as the object is ready-to-use,
                        // while rest actions still have to be submitted.
                        .filter(c -> !c.isAssignableTo(RestAction.class))
                        .filter(c -> c.getPackageName().startsWith("net.dv8tion.jda.api"))
                        .flatMap(c -> c.getMethods().stream())
                        .filter(m -> !m.getModifiers().contains(JavaModifier.SYNTHETIC))
                        .filter(m -> matchSignature(m, method))
                        .toList();

                if (overrides.isEmpty()) {
                    return;
                }

                // Check for a mismatch
                boolean baseHasAnnotation = method.isAnnotatedWith(CheckReturnValue.class);
                if (overrides.stream().anyMatch(m -> m.isAnnotatedWith(CheckReturnValue.class) != baseHasAnnotation)) {
                    String overrideDetails = overrides.stream()
                            .map(m -> "%s: %s"
                                    .formatted(
                                            formatCRVStatus(
                                                    m.isAnnotatedWith(CheckReturnValue.class), baseHasAnnotation),
                                            formatMethod(m)))
                            .collect(Collectors.joining("\n\t- ", "\t- ", ""));

                    events.add(SimpleConditionEvent.violated(
                            method,
                            "Inconsistent @CheckReturnValue status compared to base method: %s\n\t- %s: [base]\n%s"
                                    .formatted(
                                            formatMethod(method),
                                            formatCRVStatus(baseHasAnnotation, baseHasAnnotation),
                                            overrideDetails)));
                }
            }
        };
    }

    private static boolean matchSignature(JavaMethod a, JavaMethod b) {
        return a.getName().equals(b.getName()) && a.getRawParameterTypes().equals(b.getRawParameterTypes());
    }

    private static String formatMethod(JavaMethod m) {
        return "%s (%s:%d)"
                .formatted(
                        m.getFullName(),
                        m.getSourceCodeLocation().getSourceFileName(),
                        m.getSourceCodeLocation().getLineNumber());
    }

    private static String formatCRVStatus(boolean b, boolean expected) {
        return boldUnderlineIf(b ? "Present" : "Absent", b != expected);
    }

    private static String boldUnderlineIf(String str, boolean apply) {
        return apply ? "\033[31;1;4m" + str + "\033[0m" : str;
    }
}
