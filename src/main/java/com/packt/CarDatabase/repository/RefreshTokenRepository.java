//package com.packt.CarDatabase.repository;
//
//import com.packt.CarDatabase.domain.RefreshToken;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.List;
//import java.util.Optional;
//
//public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
//        Optional<RefreshToken> findByToken(String token);
//        List<RefreshToken> findByUsername(String username);
//        void deleteByUsername(String username);
//}
package com.packt.CarDatabase.repository;

import com.packt.CarDatabase.domain.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;
import java.util.Optional;

@RestResource(exported = false)
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    /**
     * Row lock so two simultaneous refreshes of the same token are processed one after the other.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findForUpdateByToken(String token);

    List<RefreshToken> findByUsername(String username);

    void deleteByUsername(String username);
}