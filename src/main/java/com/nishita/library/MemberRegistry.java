package com.nishita.library;

import java.util.Optional;

public interface MemberRegistry {
    void add(Member member);

    Optional<Member> find(String memberId);
}
