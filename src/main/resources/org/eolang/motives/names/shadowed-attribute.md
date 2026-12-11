# Shadowed Attribute

An attribute of a nested object, void or not, must not repeat the name
of an attribute of an object that encloses it.
Such code is legal, but inside the nested object the name means
the inner attribute, and the outer one is reachable only through `^`.
A reader has to know the scoping rules to tell them apart,
and a later edit that means the outer attribute gets the inner one instead.
Sibling objects may reuse names, since they never enclose each other.
The same applies to the name of a top-level object of the file:
inside a nested object that reuses it, the name no longer means
the top-level object.

Incorrect:

```eo
[a] > foo
  [a] > bar
    a > @
```

Correct:

```eo
[a] > foo
  [b] > bar
    b > @
```
