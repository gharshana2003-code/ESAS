package com.example.entity;

import com.example.enums.YearLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@ToString(exclude = { "exam", "subject", "department","block" })
@NoArgsConstructor
@Entity
@Table(name="seating_groups")
public class SeatingGroup {

   @Id
   @GeneratedValue
   private Long id;
   private String name;

   @ManyToOne
    private Exam exam;
   @ManyToOne
    private Subject subject;
   @ManyToOne
    private Department department;

   @Enumerated(EnumType.STRING)
    private YearLevel yearLevel;
    @ManyToOne
    @JoinColumn(name = "block_id")
    private Block block;


    @CreatedDate
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "seatingGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seating> seatings;

}

