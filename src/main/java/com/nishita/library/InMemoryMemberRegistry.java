package com.nishita.library;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryMemberRegistry implements MemberRegistry {
    private final Map<String, Member> membersById = new HashMap<>();

    @Override
    public void add(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("member must not be null");
        }
        if (membersById.containsKey(member.getId())) {
            throw new IllegalArgumentException("Duplicate member ID: " + member.getId());
        }
        membersById.put(member.getId(), member);
    }

    @Override
    public Optional<Member> find(String memberId) {
        if (memberId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(membersById.get(memberId));
    }
}
