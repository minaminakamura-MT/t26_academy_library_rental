package jp.co.metateam.library.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import jp.co.metateam.library.model.Account;
import jp.co.metateam.library.model.RentalManageDto;
import jp.co.metateam.library.model.Stock;
import jp.co.metateam.library.service.AccountService;
import jp.co.metateam.library.service.RentalManageService;
import jp.co.metateam.library.service.StockService;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Controller
public class RentalManageController {
    private final AccountService accountService;
    private final StockService stockService;
    private final RentalManageService rentalService;

    public RentalManageController(AccountService accountService, StockService stockService,
            RentalManageService rentalService) {
        this.accountService = accountService;
        this.stockService = stockService;
        this.rentalService = rentalService;
    }

    @GetMapping("/rental/index")
    public String index(Model model) {
        // 貸出管理テーブルから全件取得して画面に渡す
        model.addAttribute("rentalList", rentalService.findAll());
        return "rental/index";
    }

    @GetMapping("/rental/add")
    public String add(Model model) {

        model.addAttribute("rentalManageDto", new RentalManageDto());

        prepareViewData(model);
        return "rental/add";
    }

    @PostMapping("/rental/save")
    public String save(
            @ModelAttribute RentalManageDto rentalDto,
            BindingResult result,
            Model model) {

        try {

            // 1. サービス側のバリデーションおよび保存処理を呼び出し
            rentalService.save(rentalDto, result);

            if (result.hasErrors()) {
                prepareViewData(model);
                return "rental/add";
            }

        } catch (Exception e) {
            log.error("貸出登録処理中にエラーが発生しました", e);
            model.addAttribute("errorMessage", "システムエラーが発生しました。");
            prepareViewData(model);
            return "rental/add";
        }

        // 正常終了時は一覧画面へリダイレクト
        return "redirect:/rental/index";

    }

    private void prepareViewData(Model model) {
        List<Account> accountList = accountService.findAll();
        List<Stock> stockList = stockService.findStockAvailableAll();
        List<Map<String, Object>> rentalStatusList = new ArrayList<>();
        rentalStatusList.add(Map.of("value", 0, "text", "貸出待ち"));
        rentalStatusList.add(Map.of("value", 1, "text", "貸出中"));
        rentalStatusList.add(Map.of("value", 2, "text", "返却済み"));
        rentalStatusList.add(Map.of("value", 3, "text", "キャンセル"));
        model.addAttribute("accounts", accountList);
        model.addAttribute("stockList", stockList);
        model.addAttribute("rentalStatus", rentalStatusList);
    }
}