# Unnamed Receiver

An object that declares its receiver as a bare `^` in the list of voids
and then reads it must give the receiver a name.
Such code is legal, but a bare `^` only says that some parent is meant,
and a reader has to work out which one.
A name, like `p` in `[^p x]`, sits next to the other voids
and reads like any of them.

Incorrect:

```eo
[^ x] > foo
  ^.bar > @
```

Correct:

```eo
[^p x] > foo
  p.bar > @
```
