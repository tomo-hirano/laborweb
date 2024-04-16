package jp.co.mayekawa.labor.controller;

import org.springframework.batch.core.Job;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.mayekawa.labor.base.BaseLaborService;
import jp.co.mayekawa.labor.base.BaseLaborController;
import jp.co.mayekawa.labor.service.LaborService;

/**
 * コントローラー。
 */
@Controller
public class LaborController extends BaseLaborController {

	/**
	 * サービス
	 */
	@Autowired
	private LaborService laborService;

	/**
	 * エクセル読み込みJob
	 */
	@Autowired
	Job readLaborJob;

	/**
	 * ルート画面。
	 * 
	 * @return ルート画面ファイル名
	 */
	@GetMapping("/")
	public String index() {
		return "index";
	}

	@Override
	protected BaseLaborService getService() {
		return this.laborService;
	}

	@Override
	protected Job getJob() {
		return this.readLaborJob;
	}
}
