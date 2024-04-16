package jp.co.mayekawa.labor.controller;

import org.springframework.batch.core.Job;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jp.co.mayekawa.labor.base.BaseLaborService;
import jp.co.mayekawa.labor.base.BaseLaborController;
import jp.co.mayekawa.labor.service.MykriService;

/**
 * 総研向けコントローラー。
 */
@Controller
@RequestMapping("/ri")
public class MykriController extends BaseLaborController {

	/**
	 * サービス
	 */
	@Autowired
	private MykriService mykriService;

	/**
	 * エクセル読み込みJob
	 */
	@Autowired
	Job mykriReadLaborJob;

	@Override
	protected BaseLaborService getService() {
		return this.mykriService;
	}

	@Override
	protected Job getJob() {
		return this.mykriReadLaborJob;
	}
}
