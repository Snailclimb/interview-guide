package interview.guide.modules.auth.repository;

import interview.guide.modules.auth.model.UserAccountEntity;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserAccountRepository extends JpaRepository<UserAccountEntity, Long> {
  Optional<UserAccountEntity> findByUsername(String username);

  List<UserAccountEntity> findAllByOrderByIdAsc();

  boolean existsByIdAndEnabledTrueAndSessionVersion(Long id, long sessionVersion);

  @Modifying(clearAutomatically = true)
  @Query("""
      update UserAccountEntity u
      set u.passwordHash = :newHash, u.sessionVersion = u.sessionVersion + 1
      where u.id = :id and u.sessionVersion = :expectedVersion
      """)
  int updatePasswordAndRevokeSessions(
      @Param("id") Long id,
      @Param("expectedVersion") long expectedVersion,
      @Param("newHash") String newHash);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<UserAccountEntity> findForUpdateById(Long id);
}
