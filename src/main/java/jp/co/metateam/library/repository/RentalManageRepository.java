package jp.co.metateam.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import jp.co.metateam.library.model.RentalManage;

public interface RentalManageRepository
        extends JpaRepository<RentalManage, Long> {// JpaRepositoryこれを継承しているのでsave()使える

}
