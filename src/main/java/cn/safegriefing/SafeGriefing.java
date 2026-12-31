package cn.safegriefing;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SafeGriefing implements ModInitializer {

	public static final String MOD_ID = "safegriefing";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// 触发规则注册：必须早于任何世界加载，否则存档里的规则值无法被识别。
		SafeGriefingRules.init();
		LOGGER.info("[SafeGriefing] 五条保护规则已注册，默认全部开启。");
	}
}
