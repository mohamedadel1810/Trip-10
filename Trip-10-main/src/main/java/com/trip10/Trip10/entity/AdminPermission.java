package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "admin_permission")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AdminPermission {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    private boolean canVerifyDocuments;

    private boolean canRejectDocuments;

    private boolean canApproveDrivers;

    private boolean canManageAdmins;

    private boolean canManageCustomers;

    /** Master data management — currently gates ManagedLocation + LocationCategory; may cover other reference data later. */
    private boolean canManageMasterData;

    /** Gates driver account management — update/delete a driver's own data, plus creating/managing sub-drivers on a company driver's behalf. */
    private boolean canManageDrivers;
}
