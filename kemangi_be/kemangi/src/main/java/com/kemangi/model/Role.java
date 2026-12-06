package com.kemangi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "s_role")
public class Role extends BaseEntity{
    @Id
    private Long id;

    private String roleName;
    private String roleDesc;
}
