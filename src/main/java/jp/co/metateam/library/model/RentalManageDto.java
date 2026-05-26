//この以下dtoはhtmlの入力値を受け取る箱
package jp.co.metateam.library.model;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RentalManageDto {

    @NotBlank(message = "社員番号は必須です")
    private String employeeId;

    @NotNull(message = "貸出予定日は必須です")
    private LocalDate expectedRentalOn;

    @NotNull(message = "返却予定日は必須です")
    private LocalDate expectedReturnOn;

    @NotBlank(message = "在庫管理番号は必須です")
    private String stockId;

    @NotNull(message = "貸出ステータスは必須です")
    private Integer status;
}
