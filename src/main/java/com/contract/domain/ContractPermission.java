package com.contract.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.*;
import java.io.Serializable;

/**
 * موجودیت دسترسی قرارداد.
 * در این نسخه، به‌جای روابط ManyToOne، از شناسه و نام تخت استفاده شده است.
 * یکی از چهار هدف (کاربر، شخص، گروه کاربری، سمت سازمانی) باید پر شود.
 */
@Entity
@Table(name = "contract_permission")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractPermission implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    /**
     * شناسه قرارداد.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {"contractPermissions"}, allowSetters = true)
    private Contract contract;
    // داخل ContractPermission.java
    public Contract getContract() {
        return contract;
    }

    public void setContract(Contract contract) {
        this.contract = contract;
    }
    /**
     * نام قرارداد (برای نمایش).
     */
    @Column(name = "contract_name")
    private String contractName;

    /**
     * مسیر صفحه‌ای که این مجوز به آن مربوط است.
     */
    @Column(name = "page_path")
    private String pagePath;

    // ---------- هدف مجوز (یکی از این چهار) ----------

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "person_id")
    private Long personId;

    @Column(name = "person_name")
    private String personName;

    @Column(name = "user_group_id")
    private Long userGroupId;

    @Column(name = "user_group_name")
    private String userGroupName;

    @Column(name = "organizational_position_id")
    private Long organizationalPositionId;

    @Column(name = "organizational_position_name")
    private String organizationalPositionName;

    // ---------- سطوح دسترسی ----------

    @Column(name = "can_read", nullable = false)
    private boolean canRead = false;

    @Column(name = "can_edit", nullable = false)
    private boolean canEdit = false;

    // ---------- متدهای کمکی (Fluent) ----------

    public ContractPermission id(Long id) {
        this.setId(id);
        return this;
    }



    public ContractPermission contractName(String contractName) {
        this.setContractName(contractName);
        return this;
    }

    public ContractPermission pagePath(String pagePath) {
        this.setPagePath(pagePath);
        return this;
    }

    public ContractPermission userId(Long userId) {
        this.setUserId(userId);
        return this;
    }

    public ContractPermission userName(String userName) {
        this.setUserName(userName);
        return this;
    }

    public ContractPermission personId(Long personId) {
        this.setPersonId(personId);
        return this;
    }

    public ContractPermission personName(String personName) {
        this.setPersonName(personName);
        return this;
    }

    public ContractPermission userGroupId(Long userGroupId) {
        this.setUserGroupId(userGroupId);
        return this;
    }

    public ContractPermission userGroupName(String userGroupName) {
        this.setUserGroupName(userGroupName);
        return this;
    }

    public ContractPermission organizationalPositionId(Long organizationalPositionId) {
        this.setOrganizationalPositionId(organizationalPositionId);
        return this;
    }

    public ContractPermission organizationalPositionName(String organizationalPositionName) {
        this.setOrganizationalPositionName(organizationalPositionName);
        return this;
    }

    public ContractPermission canRead(boolean canRead) {
        this.setCanRead(canRead);
        return this;
    }

    public ContractPermission canEdit(boolean canEdit) {
        this.setCanEdit(canEdit);
        return this;
    }

// ---------- equals / hashCode / toString ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ContractPermission)) return false;
        return id != null && id.equals(((ContractPermission) o).id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ContractPermission{" +
                "id=" + id +
                ", contractId=" + contract.getId() +
                ", contractName='" + contractName + '\'' +
                ", pagePath='" + pagePath + '\'' +
                ", userId=" + userId +
                ", userName='" + userName + '\'' +
                ", personId=" + personId +
                ", personName='" + personName + '\'' +
                ", userGroupId=" + userGroupId +
                ", userGroupName='" + userGroupName + '\'' +
                ", organizationalPositionId=" + organizationalPositionId +
                ", organizationalPositionName='" + organizationalPositionName + '\'' +
                ", canRead=" + canRead +
                ", canEdit=" + canEdit +
                '}';
    }
}