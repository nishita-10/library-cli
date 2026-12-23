package com.nishita.library;

public final class Member {
    private final String id;
    private final String name;

    public Member(String id, String name) {
        this.id = requireNonBlank(id, "id");
        this.name = requireNonBlank(name, "name");
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Member other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Member{id='" + id + "', name='" + name + "'}";
    }
}
