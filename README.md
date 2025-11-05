# LSP Playground - IntelliJ Platform Plugin Demo

A demonstration plugin showcasing how to integrate a Language Server Protocol (LSP) server with IntelliJ IDEA, using Luau as an example language.

This plugin was created as a practical example for a talk about IntelliJ Platform plugin development and LSP integration.

<!-- Plugin description -->

This is a **demo** plugin designed to illustrate:
- How to integrate an LSP server into IntelliJ IDEA
- Proper coroutine scope management in IntelliJ plugins
- TextMate grammar highlighting
- LSP server lifecycle management through project services

<!-- Plugin description end -->

## Architecture Highlights

### Key Components

- **`LuauLspServerSupportProvider`**: Registers and configures the Luau LSP server
- **`LuauCoroutineScopeService`**: Project-level service managing coroutine scope for async LSP operations
- **`LspRenameHandler`**: Custom rename handler that delegates to the LSP server
- **`LuauTextMateBundleProvider`**: Bundled TextMate grammar for Luau highlighting

### Best Practices Demonstrated

✅ **Project Service for Coroutine Scope**: Proper lifecycle management for async operations  
✅ **LSP Protocol Integration**: Working with `textDocument/rename` requests  
✅ **Document Manipulation**: Safely applying text edits within IntelliJ's write action context

## 🛠️ Requirements

- IntelliJ IDEA (or IntelliJ Platform-based IDE)
- Java 21
- Kotlin 2.1

## 📦 Setup

1. Clone this repository
2. Open the project in IntelliJ IDEA
3. Run the plugin using the Gradle `runIde` task

## 🎤 Talk Reference

This plugin was created as a companion to the presentation: [Developing a Language Plugin: LSP versus the Joy of Learning](https://docs.google.com/presentation/d/1SHpxRCBdYXzMFNrNwceOSuNceN4--wXOXguWZVxmA1Q/edit?usp=sharing)

## ⚠️ Disclaimer

This is a **demonstration project** for educational purposes. It is not intended for production use and may not include all error handling or edge cases required for a production-ready plugin.

**Note**: For a complete guide on IntelliJ plugin development, refer to the [official IntelliJ Platform SDK documentation](https://plugins.jetbrains.com/docs/intellij/).

---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
[docs:plugin-description]: https://plugins.jetbrains.com/docs/intellij/plugin-user-experience.html#plugin-description-and-presentation
