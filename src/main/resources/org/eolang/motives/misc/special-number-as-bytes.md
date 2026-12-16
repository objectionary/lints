# Special Number as Bytes

The special numbers NaN, positive infinity, and negative infinity
have names in the home objects: `Q.nan`, `Q.pinf`, and `Q.ninf`.
Spelling out their IEEE 754 bytes hides what the value means.

Incorrect:

```eo
[] > app
  7F-F8-00-00-00-00-00-00 > x
  7F-F0-00-00-00-00-00-00 > y
  FF-F0-00-00-00-00-00-00 > z
```

Correct:

```eo
[] > app
  Q.nan > x
  Q.pinf > y
  Q.ninf > z
```
