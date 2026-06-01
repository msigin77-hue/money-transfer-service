package ru.netology.model;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TransferRequest {

    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "\\d{16}", message = "Card number must be 16 digits")
    @JsonProperty("cardFromNumber")
    private String cardFromNumber;

    @NotBlank(message = "Valid till is required")
    @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "Valid till must be in format MM/YY")
    @JsonProperty("cardFromValidTill")
    private String cardFromValidTill;

    @NotBlank(message = "CVV is required")
    @Pattern(regexp = "\\d{3}", message = "CVV must be 3 digits")
    @JsonProperty("cardFromCVV")
    private String cardFromCVV;

    @NotBlank(message = "Card to number is required")
    @Pattern(regexp = "\\d{16}", message = "Card to number must be 16 digits")
    @JsonProperty("cardToNumber")
    private String cardToNumber;

    @NotNull(message = "Amount is required")
    private Amount amount;

    // Getters and Setters
    public String getCardFromNumber() {
        return cardFromNumber;
    }

    public void setCardFromNumber(String cardFromNumber) {
        this.cardFromNumber = cardFromNumber;
    }

    public String getCardFromValidTill() {
        return cardFromValidTill;
    }

    public void setCardFromValidTill(String cardFromValidTill) {
        this.cardFromValidTill = cardFromValidTill;
    }

    public String getCardFromCVV() {
        return cardFromCVV;
    }

    public void setCardFromCVV(String cardFromCVV) {
        this.cardFromCVV = cardFromCVV;
    }

    public String getCardToNumber() {
        return cardToNumber;
    }

    public void setCardToNumber(String cardToNumber) {
        this.cardToNumber = cardToNumber;
    }

    public Amount getAmount() {
        return amount;
    }

    public void setAmount(Amount amount) {
        this.amount = amount;
    }

    public static class Amount {
        @NotNull(message = "Value is required")
        @Positive(message = "Amount must be positive")
        private Integer value;

        @NotBlank(message = "Currency is required")
        @Size(min = 3, max = 3, message = "Currency must be 3 letters")
        private String currency;

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
}