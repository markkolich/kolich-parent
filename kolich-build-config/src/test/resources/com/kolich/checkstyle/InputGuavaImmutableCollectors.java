package foobar;

public final class InputGuavaImmutableCollectors {

    public void foobar(
            final List<String> paths) {
        final List<String> immutable = paths.stream()
                .collect(ImmutableList.toImmutableList());
        final List<String> mutable = paths.stream()
                .collect(Collectors.toList()); // violation
        final List<String> commented = paths.stream()
                .collect(
                        // A comment above a call does not hide it.
                        Collectors.toList()); // violation
        final List<String> unmodifiable = paths.stream()
                .toList(); // violation
    }

}
