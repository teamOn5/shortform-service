package com.teamon5.livepick.shortform.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface ShortformLiveClipJpaRepository extends JpaRepository<ShortformLiveClipEntity, Long> {
}
