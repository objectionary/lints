# Broken Markdown in Comment

Comments are written in [Markdown](https://commonmark.org).
A code span must be closed with a backtick.
A link must have its text in brackets and its target in parentheses.
An emphasis must have both its opening and its closing marks.
Raw HTML is not allowed.
Escape a backtick, a bracket, an asterisk, or an underscore with a backslash,
if it must stay as it is.

Incorrect:

```eo
# Returns `true if the [list](https://www.eolang.org is **empty.

[] > foo
  42 > @
```

Correct:

```eo
# Returns `true` if the [list](https://www.eolang.org) is **empty**.

[] > foo
  42 > @
```
