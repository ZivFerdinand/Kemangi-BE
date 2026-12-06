package com.kemangi.model;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Getter
@Table(name = "s_user")
public class User extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private String userId;

    private String userName;

    private String password;

    private Long roleId;
}