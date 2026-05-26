package jp.co.metateam.library.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import jp.co.metateam.library.model.Account;
import jp.co.metateam.library.model.RentalManage;
import jp.co.metateam.library.model.RentalManageDto;
import jp.co.metateam.library.model.Stock;
import jp.co.metateam.library.repository.AccountRepository;
import jp.co.metateam.library.repository.RentalManageRepository;
import jp.co.metateam.library.repository.StockRepository;

@Service
public class RentalManageService {
    private final AccountRepository accountRepository;
    private final StockRepository stockRepository;
    private final RentalManageRepository rentalManageRepository;

    @Autowired
    public RentalManageService(RentalManageRepository rentalManageRepository, AccountRepository accountRepository,
            StockRepository stockRepository) {
        this.rentalManageRepository = rentalManageRepository;
        this.accountRepository = accountRepository;
        this.stockRepository = stockRepository;
    }

    public List<RentalManage> findAll() {
        return this.rentalManageRepository.findAll();
    }

    @Transactional
    public void save(RentalManageDto rentalManageDto, BindingResult result) throws Exception {
        // 社員と在庫の情報をデータベースから取得
        Account account = this.accountRepository.findByEmployeeId(rentalManageDto.getEmployeeId()).orElse(null);
        if (account == null) {
            result.rejectValue("employeeId", "error.employeeId", "指定された社員番号が存在しません");
        }
        Stock stock = this.stockRepository.findById(rentalManageDto.getStockId()).orElse(null);
        if (stock == null) {
            result.rejectValue("stockId", "error.stockId", "指定された在庫が存在しません");
        }
        // ここまでのチェックでエラーがあれば、これ以降の処理（NullPointerException防止）のために一度戻る
        if (result.hasErrors()) {
            return;
        }
        // 貸出予定日 ＜ 返却予定日 のチェック
        if (rentalManageDto.getExpectedRentalOn().isAfter(rentalManageDto.getExpectedReturnOn())) {
            result.rejectValue("expectedRentalOn", "error.expectedRentalOn", "貸出予定日は返却予定日より前の日付を入力してください");
        }
        // 日付と貸出ステータスの連動・矛盾チェック
        LocalDate today = LocalDate.now();
        LocalDate expectedRentalOn = rentalManageDto.getExpectedRentalOn();
        Integer status = rentalManageDto.getStatus(); //
        if (expectedRentalOn.isAfter(today) && status != 0) {
            result.rejectValue("status", "error.status", "貸出予定日が明日以降の場合、ステータスは「貸出待ち」にしてください");
        }
        // 対象書籍の在庫ステータスが「貸出可(0)」かチェック
        if (stock.getStatus() != 0) {
            result.rejectValue("stockId", "error.stockId", "この書籍は現在貸出可能ではありません");
        }

        long overlappingCount = this.rentalManageRepository.countByStockIdAndPeriod(
                rentalManageDto.getStockId(),
                rentalManageDto.getExpectedRentalOn(),
                rentalManageDto.getExpectedReturnOn());
        if (overlappingCount > 0) {
            result.rejectValue("expectedRentalOn", "error.expectedRentalOn", "指定された期間は、既に他の貸出予定が入っています");
            result.rejectValue("expectedReturnOn", "error.expectedReturnOn", "指定された期間は、既に他の貸出予定が入っています");
        }
        // エラーが1つでもあれば保存せずに戻る
        if (result.hasErrors()) {
            return;
        }
        // DBへの保存処理
        RentalManage rentalManage = new RentalManage();
        rentalManage.setAccount(account);
        rentalManage.setStock(stock);
        rentalManage.setStatus(rentalManageDto.getStatus());
        rentalManage.setExpectedRentalOn(rentalManageDto.getExpectedRentalOn());
        rentalManage.setExpectedReturnOn(rentalManageDto.getExpectedReturnOn());
        // ステータスが「貸出中(1)」であれば貸出実績日を現在時刻でセット
        if (status == 1) {
            rentalManage.setRentaledAt(LocalDateTime.now());
        }
        this.rentalManageRepository.save(rentalManage);
    }
}