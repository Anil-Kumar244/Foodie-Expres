package fe.Utility;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class OrderStatus {

	public static final List<String> ALL = Arrays.asList(
			"PLACED", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED");

	public static boolean isFinal(String status) {
		return "DELIVERED".equals(status) || "CANCELLED".equals(status);
	}

	// the statuses an ADMIN may move an order to.
	// OUT_FOR_DELIVERY and DELIVERED belong to the delivery agent.
	public static List<String> adminNext(String current) {
		if (current == null) {
			return Collections.emptyList();
		}
		switch (current) {
		case "PLACED":
			return Arrays.asList("CONFIRMED", "PREPARING", "CANCELLED");
		case "CONFIRMED":
			return Arrays.asList("PREPARING", "CANCELLED");
		case "PREPARING":
		case "OUT_FOR_DELIVERY":
			return Arrays.asList("CANCELLED");
		default:
			return Collections.emptyList();
		}
	}

	public static String label(String status) {
		return status == null ? "" : status.replace('_', ' ');
	}

	public static String cssClass(String status) {
		return status == null ? "" : status.toLowerCase().replace('_', '-');
	}
}