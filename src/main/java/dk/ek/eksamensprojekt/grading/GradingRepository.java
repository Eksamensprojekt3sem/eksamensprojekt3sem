package dk.ek.eksamensprojekt.grading;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface GradingRepository extends JpaRepository<Grading, Long> {

    List<Grading> findByMemberIdOrderByGradedOnDescIdDesc(Long memberId);
}
