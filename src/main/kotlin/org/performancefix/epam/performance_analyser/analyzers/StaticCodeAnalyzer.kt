package org.performancefix.epam.performance_analyser.analyzers

import com.github.javaparser.JavaParser
import com.github.javaparser.ast.CompilationUnit
import com.github.javaparser.ast.ImportDeclaration
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration
import com.github.javaparser.ast.body.MethodDeclaration
import com.github.javaparser.ast.body.VariableDeclarator
import com.github.javaparser.ast.expr.MethodCallExpr
import com.github.javaparser.ast.stmt.*
import com.github.javaparser.ast.visitor.VoidVisitorAdapter
import org.performancefix.epam.performance_analyser.models.*
import java.nio.file.Files
import java.nio.file.Path

class StaticCodeAnalyzer {

    private val javaParser = JavaParser()

    fun analyzeComplexity(filePath: String): ComplexityMetrics {
        val code = Files.readString(Path.of(filePath))
        val parseResult = javaParser.parse(code)

        if (!parseResult.isSuccessful) {
            throw IllegalArgumentException("Failed to parse Java file: $filePath")
        }

        val compilationUnit = parseResult.result.orElseThrow()
        val visitor = ComplexityVisitor()
        visitor.visit(compilationUnit, null)

        return ComplexityMetrics(
                cyclomaticComplexity = visitor.cyclomaticComplexity,
                cognitiveComplexity = visitor.cognitiveComplexity,
                linesOfCode = code.lines().size,
                numberOfMethods = visitor.numberOfMethods,
                numberOfClasses = visitor.numberOfClasses,
                nestingDepth = visitor.maxNestingDepth,
                methodComplexities = visitor.methodComplexities.toMap()
        )
    }

    fun analyzeMemoryUsage(filePath: String): MemoryAnalysis {
        val code = Files.readString(Path.of(filePath))
        val parseResult = javaParser.parse(code)

        if (!parseResult.isSuccessful) {
            throw IllegalArgumentException("Failed to parse Java file: $filePath")
        }

        val compilationUnit = parseResult.result.orElseThrow()
        val visitor = MemoryAnalysisVisitor()
        visitor.visit(compilationUnit, null)

        return MemoryAnalysis(
                estimatedHeapUsage = visitor.estimatedHeapUsage,
                estimatedStackUsage = visitor.estimatedStackUsage,
                hotspots = visitor.memoryHotspots.toList(),
                variableMemoryUsage = visitor.variableMemoryUsage.toMap(),
                efficiency = visitor.memoryEfficiency
        )
    }

    fun analyzeCodeSummary(filePath: String): CodeSummary {
        val code = Files.readString(Path.of(filePath))
        val parseResult = javaParser.parse(code)

        if (!parseResult.isSuccessful) {
            throw IllegalArgumentException("Failed to parse Java file: $filePath")
        }

        val compilationUnit = parseResult.result.orElseThrow()
        val visitor = CodeSummaryVisitor()
        visitor.visit(compilationUnit, null)

        return CodeSummary(
                purpose = visitor.inferPurpose(),
                mainFunctionality = visitor.getMainFunctionality(),
                designPatterns = visitor.detectDesignPatterns(),
                dependencies = visitor.getDependencies(),
                complexity = visitor.getComplexityAssessment(),
                maintainability = visitor.getMaintainabilityScore()
        )
    }

    fun generateBasicOptimizations(filePath: String): List<PerformanceSuggestion> {
        val code = Files.readString(Path.of(filePath))
        val parseResult = javaParser.parse(code)

        if (!parseResult.isSuccessful) {
            return emptyList()
        }

        val compilationUnit = parseResult.result.orElseThrow()
        val visitor = OptimizationVisitor()
        visitor.visit(compilationUnit, null)

        return visitor.getSuggestions()
    }

    private class ComplexityVisitor : VoidVisitorAdapter<Void?>() {
        var cyclomaticComplexity = 1 // Base complexity
        var cognitiveComplexity = 0
        var numberOfMethods = 0
        var numberOfClasses = 0
        var currentNestingDepth = 0
        var maxNestingDepth = 0
        val methodComplexities = mutableMapOf<String, Int>()
        private var currentMethod: String? = null
        private var currentMethodComplexity = 0

        override fun visit(n: ClassOrInterfaceDeclaration, arg: Void?) {
            numberOfClasses++
            super.visit(n, arg)
        }

        override fun visit(n: MethodDeclaration, arg: Void?) {
            numberOfMethods++
            currentMethod = n.nameAsString
            currentMethodComplexity = 1 // Base complexity for method

            super.visit(n, arg)

            currentMethod?.let { methodComplexities[it] = currentMethodComplexity }
            currentMethod = null
        }

        override fun visit(n: IfStmt, arg: Void?) {
            cyclomaticComplexity++
            cognitiveComplexity++
            if (currentMethod != null) currentMethodComplexity++

            currentNestingDepth++
            maxNestingDepth = maxOf(maxNestingDepth, currentNestingDepth)

            super.visit(n, arg)

            currentNestingDepth--
        }

        override fun visit(n: ForStmt, arg: Void?) {
            cyclomaticComplexity++
            cognitiveComplexity += (1 + currentNestingDepth)
            if (currentMethod != null) currentMethodComplexity++

            currentNestingDepth++
            maxNestingDepth = maxOf(maxNestingDepth, currentNestingDepth)

            super.visit(n, arg)

            currentNestingDepth--
        }

        override fun visit(n: ForEachStmt, arg: Void?) {
            cyclomaticComplexity++
            cognitiveComplexity += (1 + currentNestingDepth)
            if (currentMethod != null) currentMethodComplexity++

            currentNestingDepth++
            maxNestingDepth = maxOf(maxNestingDepth, currentNestingDepth)

            super.visit(n, arg)

            currentNestingDepth--
        }

        override fun visit(n: WhileStmt, arg: Void?) {
            cyclomaticComplexity++
            cognitiveComplexity += (1 + currentNestingDepth)
            if (currentMethod != null) currentMethodComplexity++

            currentNestingDepth++
            maxNestingDepth = maxOf(maxNestingDepth, currentNestingDepth)

            super.visit(n, arg)

            currentNestingDepth--
        }

        override fun visit(n: DoStmt, arg: Void?) {
            cyclomaticComplexity++
            cognitiveComplexity += (1 + currentNestingDepth)
            if (currentMethod != null) currentMethodComplexity++

            currentNestingDepth++
            maxNestingDepth = maxOf(maxNestingDepth, currentNestingDepth)

            super.visit(n, arg)

            currentNestingDepth--
        }

        override fun visit(n: SwitchStmt, arg: Void?) {
            cyclomaticComplexity += n.entries.size
            cognitiveComplexity += (1 + currentNestingDepth)
            if (currentMethod != null) currentMethodComplexity += n.entries.size

            super.visit(n, arg)
        }

        override fun visit(n: TryStmt, arg: Void?) {
            cyclomaticComplexity++
            cognitiveComplexity++
            if (currentMethod != null) currentMethodComplexity++

            super.visit(n, arg)
        }
    }

    private class MemoryAnalysisVisitor : VoidVisitorAdapter<Void?>() {
        var estimatedHeapUsage = 0L
        var estimatedStackUsage = 0L
        val memoryHotspots = mutableListOf<MemoryHotspot>()
        val variableMemoryUsage = mutableMapOf<String, Long>()
        var memoryEfficiency = MemoryEfficiencyRating.GOOD

        override fun visit(n: MethodDeclaration, arg: Void?) {
            // Estimate stack usage for method
            estimatedStackUsage += 64 // Base method overhead

            // Check for potential memory issues
            if (n.parameters.size > 5) {
                memoryHotspots.add(MemoryHotspot(
                        location = "Method: ${n.nameAsString}",
                        description = "Method has many parameters (${n.parameters.size})",
                        estimatedUsage = n.parameters.size * 8L,
                        severity = HotspotSeverity.MEDIUM,
                        suggestion = "Consider using a parameter object or builder pattern"
                ))
            }

            super.visit(n, arg)
        }

        override fun visit(n: VariableDeclarator, arg: Void?) {
            val varName = n.nameAsString
            val estimatedSize = estimateVariableSize(n.typeAsString)

            variableMemoryUsage[varName] = estimatedSize
            estimatedHeapUsage += estimatedSize

            // Check for potential memory hotspots
            if (n.typeAsString.contains("List") || n.typeAsString.contains("Map") || n.typeAsString.contains("Set")) {
                memoryHotspots.add(MemoryHotspot(
                        location = "Variable: $varName",
                        description = "Collection variable - potential memory growth",
                        estimatedUsage = estimatedSize,
                        severity = HotspotSeverity.LOW,
                        suggestion = "Consider using specific collection size or streaming operations"
                ))
            }

            super.visit(n, arg)
        }


        override fun visit(n: ForEachStmt, arg: Void?) {
            // Check for nested loops
            val nestedLoops = countNestedLoopsForEach(n)
            if (nestedLoops > 1) {
                memoryHotspots.add(MemoryHotspot(
                        location = "Nested loops in foreach statement",
                        description = "Nested loops detected - O(n²) or higher complexity",
                        estimatedUsage = 1024L,
                        severity = HotspotSeverity.HIGH,
                        suggestion = "Consider optimizing algorithm or using different data structures"
                ))
            }

            super.visit(n, arg)
        }

        private fun estimateVariableSize(type: String): Long {
            return when {
                type.contains("int") || type.contains("Integer") -> 4L
                type.contains("long") || type.contains("Long") -> 8L
                type.contains("double") || type.contains("Double") -> 8L
                type.contains("float") || type.contains("Float") -> 4L
                type.contains("boolean") || type.contains("Boolean") -> 1L
                type.contains("byte") || type.contains("Byte") -> 1L
                type.contains("short") || type.contains("Short") -> 2L
                type.contains("char") || type.contains("Character") -> 2L
                type.contains("String") -> 40L // Average string size
                type.contains("List") || type.contains("ArrayList") -> 100L
                type.contains("Map") || type.contains("HashMap") -> 150L
                type.contains("Set") || type.contains("HashSet") -> 120L
                type.contains("StringBuilder") -> 80L
                else -> 32L // Default object overhead
            }
        }


        private fun countNestedLoopsForEach(stmt: ForEachStmt): Int {
            var count = 1
            stmt.body.let { body ->
                if (body is BlockStmt) {
                    body.statements.forEach { innerStmt ->
                        if (innerStmt is ForStmt || innerStmt is ForEachStmt || innerStmt is WhileStmt) {
                            count++
                        }
                    }
                }
            }
            return count
        }
    }

    private class CodeSummaryVisitor : VoidVisitorAdapter<Void?>() {
        private val classes = mutableListOf<String>()
        private val methods = mutableListOf<String>()
        private val methodCalls = mutableListOf<String>()
        private val imports = mutableListOf<String>()

        override fun visit(n: CompilationUnit, arg: Void?) {
            // Collect imports
            n.imports.forEach { import ->
                imports.add(import.nameAsString)
            }
            super.visit(n, arg)
        }

        override fun visit(n: ClassOrInterfaceDeclaration, arg: Void?) {
            classes.add(n.nameAsString)
            super.visit(n, arg)
        }

        override fun visit(n: MethodDeclaration, arg: Void?) {
            methods.add(n.nameAsString)
            super.visit(
                    n, arg)
        }

        override fun visit(n: MethodCallExpr, arg: Void?) {
            methodCalls.add(n.nameAsString)
            super.visit(n, arg)
        }

        fun inferPurpose(): String {
            return when {
                classes.any { it.contains("Controller", ignoreCase = true) } -> "Web Controller - Handles HTTP requests"
                classes.any { it.contains("Service", ignoreCase = true) } -> "Service Layer - Business logic implementation"
                classes.any { it.contains("Repository", ignoreCase = true) || it.contains("DAO", ignoreCase = true) } -> "Data Access - Database operations"
                classes.any { it.contains("Model", ignoreCase = true) || it.contains("Entity", ignoreCase = true) } -> "Data Model - Represents business entities"
                classes.any { it.contains("Util", ignoreCase = true) || it.contains("Helper", ignoreCase = true) } -> "Utility Class - Helper functions"
                methods.any { it.contains("main") } -> "Main Application - Entry point"
                imports.any { it.contains("javax.servlet") || it.contains("org.springframework.web") } -> "Web Component"
                imports.any { it.contains("javax.persistence") || it.contains("org.hibernate") } -> "Data Persistence Component"
                else -> "General Purpose Class - Mixed functionality"
            }
        }

        fun getMainFunctionality(): List<String> {
            val functionality = mutableListOf<String>()

            if (methodCalls.any { it.contains("save", ignoreCase = true) || it.contains("insert", ignoreCase = true) || it.contains("persist", ignoreCase = true) }) {
                functionality.add("Data persistence operations")
            }
            if (methodCalls.any { it.contains("find", ignoreCase = true) || it.contains("get", ignoreCase = true) || it.contains("select", ignoreCase = true) || it.contains("query", ignoreCase = true) }) {
                functionality.add("Data retrieval operations")
            }
            if (methodCalls.any { it.contains("update", ignoreCase = true) || it.contains("modify", ignoreCase = true) || it.contains("edit", ignoreCase = true) }) {
                functionality.add("Data modification operations")
            }
            if (methodCalls.any { it.contains("delete", ignoreCase = true) || it.contains("remove", ignoreCase = true) }) {
                functionality.add("Data deletion operations")
            }
            if (methodCalls.any { it.contains("validate", ignoreCase = true) || it.contains("check", ignoreCase = true) || it.contains("verify", ignoreCase = true) }) {
                functionality.add("Data validation")
            }
            if (methodCalls.any { it.contains("calculate", ignoreCase = true) || it.contains("compute", ignoreCase = true) || it.contains("process", ignoreCase = true) }) {
                functionality.add("Mathematical computations")
            }
            if (methods.any { it.contains("toString") || it.contains("equals") || it.contains("hashCode") }) {
                functionality.add("Object operations")
            }

            return functionality.ifEmpty { listOf("General processing") }
        }

        fun detectDesignPatterns(): List<String> {
            val patterns = mutableListOf<String>()

            if (classes.any { it.contains("Factory", ignoreCase = true) }) patterns.add("Factory Pattern")
            if (classes.any { it.contains("Builder", ignoreCase = true) }) patterns.add("Builder Pattern")
            if (classes.any { it.contains("Singleton", ignoreCase = true) }) patterns.add("Singleton Pattern")
            if (classes.any { it.contains("Observer", ignoreCase = true) }) patterns.add("Observer Pattern")
            if (classes.any { it.contains("Strategy", ignoreCase = true) }) patterns.add("Strategy Pattern")
            if (classes.any { it.contains("Adapter", ignoreCase = true) }) patterns.add("Adapter Pattern")
            if (methods.any { it.contains("getInstance") }) patterns.add("Singleton Pattern")
            if (methods.any { it.contains("create") && classes.any { it.contains("Factory") } }) patterns.add("Factory Method Pattern")

            return patterns
        }

        fun getDependencies(): List<String> {
            return imports.take(5) // Show top 5 imports
        }

        fun getComplexityAssessment(): String {
            return when {
                methods.size > 20 -> "High complexity - Many methods (${methods.size})"
                methods.size > 10 -> "Medium complexity - Moderate number of methods (${methods.size})"
                methods.size > 5 -> "Low-Medium complexity - Several methods (${methods.size})"
                else -> "Low complexity - Simple structure (${methods.size} methods)"
            }
        }

        fun getMaintainabilityScore(): Double {
            var score = 100.0

            if (methods.size > 15) score -= 20
            if (classes.size > 5) score -= 15
            if (methods.any { it.length > 20 }) score -= 10 // Long method names
            if (imports.size > 20) score -= 10 // Too many dependencies

            return maxOf(0.0, score)
        }
    }

    private class OptimizationVisitor : VoidVisitorAdapter<Void?>() {
        private val suggestions = mutableListOf<PerformanceSuggestion>()

        override fun visit(n: MethodDeclaration, arg: Void?) {
            // Check method length
            val bodySize = n.body.map { it.statements.size }.orElse(0)
            if (bodySize > 20) {
                suggestions.add(PerformanceSuggestion(
                        title = "Long Method Detected",
                        description = "Method '${n.nameAsString}' has $bodySize statements. Consider breaking it into smaller methods for better readability and maintainability.",
                        type = SuggestionType.ALGORITHM_IMPROVEMENT,
                        priority = SuggestionPriority.MEDIUM,
                        codeExample = "// Split into smaller, focused methods\nprivate void ${n.nameAsString}Part1() {\n    // First part of logic\n}\n\nprivate void ${n.nameAsString}Part2() {\n    // Second part of logic\n}",
                        location = "Method: ${n.nameAsString}",
                        estimatedImpact = 25.0
                ))
            }

            // Check parameter count
            if (n.parameters.size > 4) {
                suggestions.add(PerformanceSuggestion(
                        title = "Too Many Parameters",
                        description = "Method '${n.nameAsString}' has ${n.parameters.size} parameters. Consider using a parameter object to improve readability.",
                        type = SuggestionType.DATA_STRUCTURE,
                        priority = SuggestionPriority.LOW,
                        codeExample = "// Create a parameter object\nclass ${n.nameAsString.replaceFirstChar { it.uppercase() }}Params {\n    // Group related parameters here\n}",
                        location = "Method: ${n.nameAsString}",
                        estimatedImpact = 15.0
                ))
            }

            super.visit(n, arg)
        }

        override fun visit(n: ForStmt, arg: Void?) {
            // Check for potential optimization in loops
            suggestions.add(PerformanceSuggestion(
                    title = "Loop Optimization Opportunity",
                    description = "Consider using enhanced for-loop or Stream API for better readability and potential performance improvements.",
                    type = SuggestionType.LOOP_OPTIMIZATION,
                    priority = SuggestionPriority.LOW,
                    codeExample = "// Use enhanced for-loop:\nfor (Type item : collection) {\n    // process item\n}\n\n// Or use streams:\ncollection.stream()\n    .filter(condition)\n    .map(transformation)\n    .collect(Collectors.toList());",
                    location = "For loop",
                    estimatedImpact = 10.0
            ))

            super.visit(n, arg)
        }

        override fun visit(n: WhileStmt, arg: Void?) {
            suggestions.add(PerformanceSuggestion(
                    title = "While Loop Review",
                    description = "Review while loop for potential optimization or conversion to enhanced for-loop if iterating over collections.",
                    type = SuggestionType.LOOP_OPTIMIZATION,
                    priority = SuggestionPriority.LOW,
                    codeExample = "// If iterating over collection, consider:\nfor (Type item : collection) {\n    // process item\n}",
                    location = "While loop",
                    estimatedImpact = 8.0
            ))

            super.visit(n, arg)
        }

        override fun visit(n: MethodCallExpr, arg: Void?) {
            // Check for string concatenation
            if (n.nameAsString.equals("concat", ignoreCase = true)) {
                suggestions.add(PerformanceSuggestion(
                        title = "String Concatenation Optimization",
                        description = "Consider using StringBuilder for multiple string concatenations to improve performance.",
                        type = SuggestionType.MEMORY_OPTIMIZATION,
                        priority = SuggestionPriority.MEDIUM,
                        codeExample = "// Instead of multiple concat() calls:\nStringBuilder sb = new StringBuilder();\nsb.append(str1);\nsb.append(str2);\nreturn sb.toString();",
                        location = "String concatenation",
                        estimatedImpact = 30.0
                ))
            }

            // Check for System.out.println in production code
            if (n.nameAsString.equals("println") && n.scope.isPresent &&
                    n.scope.get().toString().contains("System.out")) {
                suggestions.add(PerformanceSuggestion(
                        title = "Console Output in Production Code",
                        description = "Consider using a proper logging framework instead of System.out.println for better performance and control.",
                        type = SuggestionType.RESOURCE_MANAGEMENT
                        ,
                        priority = SuggestionPriority.MEDIUM,
                        codeExample = "// Use logging framework:\nprivate static final Logger logger = LoggerFactory.getLogger(ClassName.class);\nlogger.info(\"Your message here\");",
                        location = "Console output",
                        estimatedImpact = 20.0
                ))
            }

            super.visit(n, arg)
        }

        fun getSuggestions(): List<PerformanceSuggestion> = suggestions
    }
}