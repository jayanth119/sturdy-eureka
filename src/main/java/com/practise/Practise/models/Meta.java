package com.practise.Practise.models;

import jakarta.persistence.Embeddable;
import java.time.Instant;


@Embeddable
public class Meta {
    private Instant createdAt;
    private Instant updatedAt;
    private String barcode;
    private String qrCode;

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }
}
