package net.hosenka.shinobipvpbalanced.client;

import net.hosenka.shinobipvpbalanced.common.Common;
import net.hosenka.shinobipvpbalanced.network.interfaces.IClient;

public class Client extends Common implements IClient {
    public static Client INSTANCE = new Client();
}
