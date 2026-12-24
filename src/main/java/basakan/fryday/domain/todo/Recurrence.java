package basakan.fryday.domain.todo;

import basakan.fryday.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "recurrence", indexes = {
        @Index(name = "idx_recurrence_user", columnList = "user_id, is_deleted")
})
public class Recurrence extends BaseEntity {

    @Column(nullable = false)
    private long userId;

    @Column(nullable = false)
    private long categoryId;

    @Column(nullable = false)
    private String description;

    @Column(length = 300)
    private String memo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecurrenceType type;

    private String frequencyValues;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    // 운영 DB 는 VARCHAR 로 만들어져 있다. MySQL enum 으로 두면 값을 추가할 때마다 스키마를 바꿔야 한다
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @ColumnDefault("'NONE'")
    @Column(nullable = false, length = 10)
    private EndType endType;

    // 운영 DB 컬럼이 TIME(6) 이다
    @Column(secondPrecision = 6)
    private LocalTime notificationTime;

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean isDeleted;

    @Column(nullable = false)
    private LocalDate lastGeneratedDate;

    @Builder
    public Recurrence(long userId, long categoryId, String description, String memo, RecurrenceType type,
                      String frequencyValues, LocalDate startDate, LocalDate endDate, EndType endType,
                      LocalTime notificationTime, LocalDate lastGeneratedDate) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.description = description;
        this.memo = memo;
        this.type = type;
        this.frequencyValues = frequencyValues;
        this.startDate = startDate;
        this.endDate = endDate;
        this.endType = endType != null ? endType : (endDate != null ? EndType.UNTIL : EndType.NONE);
        this.notificationTime = notificationTime;
        this.isDeleted = false;
        this.lastGeneratedDate = lastGeneratedDate;
    }

    public boolean isAlarmEnabled() {
        return notificationTime != null;
    }

    public void updateLastGeneratedDate(LocalDate date) {
        this.lastGeneratedDate = date;
    }

    public void update(RecurrenceType type, String frequencyValues, LocalDate startDate,
                      LocalDate endDate, LocalTime notificationTime) {
        this.type = type;
        this.frequencyValues = frequencyValues;
        this.startDate = startDate;
        this.endDate = endDate;
        this.endType = (endDate != null) ? EndType.UNTIL : EndType.NONE;
        this.notificationTime = notificationTime;
    }

    /** 반복 규칙 자체를 변경 (type, frequencyValues, startDate, endDate) */
    public void updateRule(RecurrenceType type, String frequencyValues, LocalDate startDate, LocalDate endDate) {
        this.type = type;
        this.frequencyValues = frequencyValues;
        this.startDate = startDate;
        this.endDate = endDate;
        this.endType = (endDate != null) ? EndType.UNTIL : EndType.NONE;
    }

    /** this_and_future 수정/삭제 시 기존 Master를 exclusiveDate 하루 전에 종료 */
    public void terminateAt(LocalDate exclusiveDate) {
        this.endType = EndType.UNTIL;
        this.endDate = exclusiveDate.minusDays(1);
    }

    /** 전체 삭제 시 Master soft delete */
    public void markDeleted() {
        this.isDeleted = true;
    }

    public void updateContent(String description, String memo, LocalTime notificationTime) {
        if (description != null) this.description = description;
        if (memo != null) this.memo = memo;
        this.notificationTime = notificationTime;
    }
}
