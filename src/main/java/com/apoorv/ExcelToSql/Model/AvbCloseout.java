package com.apoorv.ExcelToSql.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Table(name="avb_closeout")
@Entity
@Data
public class AvbCloseout {
    @Id
    @Column(name="avb_sku")
    private String avbSku;

    @Column(name = "closeout_id", nullable = false)
    private String closeoutId;

    @Column(name = "linq_id", nullable = false)
    private Integer linqId;

    @Column(name = "avb_status", nullable = false)
    private String avbStatus;

    @Column(name = "closeout_type", nullable = false)
    private String closeoutType;

    @Column(name = "avb_brand", nullable = false)
    private String avbBrand;
}
