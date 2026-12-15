package foobar;

public final class InputConstantOnTheLeftOfEquals {

    public void foobar(
            final Foobar foobar) {
        if (Foobar.Type.FILE.equals(foobar.getType())) {
            return;
        }

        if (foobar.getType().equals(Foobar.Type.FILE)) { // violation
            return;
        }

        if (foobar.getType().equals(FOOBAR_TYPE)) { // violation
            return;
        }

        final boolean same = foobar
                // A comment above a call does not hide it.
                .equals(FOOBAR); // violation
    }

}
