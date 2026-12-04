# Mystery object

Every object referred to by a bare name must be defined in the program,
imported with `+alias`, or be a root object [located in home][home].
Otherwise, the parser turns the name into `Φ.NAME`,
which points nowhere at runtime.

Incorrect:

```eo
# Foo.

[] > foo
  bar 42 > x
```

Here, `bar` is neither defined in the program, nor imported,
nor a root object of home.

Correct:

```eo
# Foo.

[] > foo
  [t] > bar
    t > @
  bar 42 > x
```

Objects of nested home packages, like `as-number` in `bytes`,
are not root objects, so they must be imported with `+alias`.

[home]: https://github.com/objectionary/home/tree/master/objects
