package me.pann.tearrow;

import me.pann.tearrow.dearrow.DeArrowClient;
import me.pann.tearrow.service.TeArrowService;
import me.pann.tearrow.telegram.TeArrowBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class Main {
	private static final Logger logger = LoggerFactory.getLogger(Main.class);

	static void main() {
		try {
			String botToken = System.getenv("TELEGRAM_BOT_TOKEN");
			if (botToken == null || botToken.isBlank()) {
				IO.println("Please set the TELEGRAM_BOT_TOKEN environment variable with your bot token.");
				return;
			}

			TeArrowBot bot = new TeArrowBot(new TeArrowService(new DeArrowClient()), new OkHttpTelegramClient(botToken));
			bot.registerCommands();

			TelegramBotsLongPollingApplication botApplication = new TelegramBotsLongPollingApplication();
			botApplication.registerBot(botToken, bot);
		} catch (TelegramApiException e) {
			logger.error("Failed to start bot", e);
			System.exit(1);
		}
	}
}
