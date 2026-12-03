package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "gradings")
class Grading {

    static final int COMMENT_MAX_LENGTH = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false)
    private Long memberId;

    @Enumerated (EnumType.STRING)
    @Column (nullable = false)
    private BeltGrade grade;

    @Column (nullable = false)
    private LocalDate gradedOn;

    @Enumerated (EnumType.STRING)
    @Column (nullable = false)
    private GradingResult result;

    @Column (length = COMMENT_MAX_LENGTH)
    private String comment;


    protected Grading(){}

    private Grading(Long memberId, BeltGrade grade,
                    LocalDate gradedOn, GradingResult result,
                    String comment) {
        this.memberId=memberId;
        this.grade=grade;
        this.gradedOn=gradedOn;
        this.result=result;
        this.comment=comment;
    }

    static Grading create(Long memberId,
                          BeltGrade grade,
                          LocalDate gradedOn,
                          GradingResult result,
                          String comment) {

        if (memberId == null) {
            throw new InvalidInputException("Medlems-id skal angives.");
        }

        if (grade == null) {
            throw new InvalidInputException("Bæltegrad skal angives.");
        }

        if (gradedOn == null) {
            throw new InvalidInputException("Gradueringsdato skal angives.");
        }

        if (result == null) {
            throw new InvalidInputException("Gradueringsresultat skal angives.");
        }

        if (comment != null && comment.length() > COMMENT_MAX_LENGTH) {
            throw new InvalidInputException(
                    "Kommentaren må højst indeholde " + COMMENT_MAX_LENGTH + " tegn.");
        }

        if (comment != null && comment.isBlank()) {
            comment = null;
        }


        return new Grading(memberId, grade, gradedOn, result, comment);
    }


    public Long getId() {
        return id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public BeltGrade getGrade() {
        return grade;
    }

    public LocalDate getGradedOn() {
        return gradedOn;
    }

    public GradingResult getResult() {
        return result;
    }

    public String getComment() {
        return comment;
    }
   Long getId() {
        return id;
    }

   Long getMemberId() {
        return memberId;
    }

   BeltGrade getGrade() {
        return grade;
    }

   LocalDate getGradedOn() {
        return gradedOn;
    }

   GradingResult getResult() {
        return result;
    }

   String getComment() {
        return comment;
    }
}
