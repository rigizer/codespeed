package com.d208.cs.common.entity.amazon;

import com.d208.cs.common.entity.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "AWS_S3_HISTORY")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class AWSS3History extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    //    @NotNull
    //    @ManyToOne(fetch = FetchType.LAZY)
    //    @JoinColumn(name = "MEMBER_ID")
    //    private Member member;

    @NotNull
    @Column(length = 600)
    private String fileUrl;

    @NotNull
    @Column(length = 200)
    private String contentType;

    @NotNull
    private Long size;

    @NotNull
    @Column(length = 200)
    private String name;

    @NotNull
    @Column(length = 200)
    private String extension;
}
