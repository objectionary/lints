# Unused Parent

An object that declares its parent in the list of voids,
as a bare `^` or with a name, like `^p`, must read it.
Such a declaration turns the object into something that must be
dispatched off a parent, yet when nothing in its body,
nor in any object nested inside it, reads that parent,
a reader is left guessing why the object declares it.

Incorrect:

```eo
[^ x] > foo
  x.plus 1 > @
```

Incorrect:

```eo
[^p x] > foo
  x.plus 1 > @
```

Correct:

```eo
[x] > foo
  x.plus 1 > @
```

Correct:

```eo
[^p x] > foo
  p.plus x > @
```

An atom is never reported, since its native code may read the parent.
