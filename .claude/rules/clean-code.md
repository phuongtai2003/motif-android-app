---
paths:
  - "**/*.kt"
---

# Clean code

From "Clean Code" by Robert C. Martin, adapted to Kotlin and Compose. `preferences.md` and `conventions.md` win when they disagree with this file.

- **Names:** say what it is or does, with no abbreviations. Classes are nouns, functions are verbs, booleans read as a question (`isLoading`). Use one word for one idea everywhere.
- **Functions:** do one thing at one level of detail. Aim for under 20 lines and at most 3 parameters. Composables and constructors may go over.
- **Flags:** split a function in two when a boolean parameter picks between two behaviors. UI state such as `enabled` is fine.
- **Side effects:** a function changes something or returns an answer, not both. Its name must not hide a change.
- **Nesting:** return early. Keep at most 2 levels of nesting in logic (Compose layouts may go deeper).
- **Classes:** one reason to change. Split a class when you need "and" to describe it, not only because it is long.
- **Duplication:** extract knowledge that is repeated. Leave code that only looks alike.
- **Magic values:** name a number or string whose meaning is not obvious.
- **Null:** return an empty list instead of `null`, and a sealed result when the caller must know why something failed. Use `!!` only in tests.
- **Neighbors:** talk to direct collaborators only. Avoid chains such as `a.b.c.doIt()`.
- **Tests:** one behavior per test, in the order arrange, act, assert. Tests are fast and don't depend on each other.
- **Clean up:** delete dead code. Leave the code you touch a little cleaner, but don't refactor unrelated code.

Before you finish, reread the diff once: can a newer person understand each function from its name and body alone?
