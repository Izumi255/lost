package com.lost.client.session;

import com.lost.client.network.NetworkClient;
import com.lost.shared.world.GameMap;
import com.lost.shared.entity.Player;

public class GameSession {
    private static GameSession instance;

    private NetworkClient networkClient;
    private GameMap gameMap;
    private Player localPlayer;

    private GameSession() {
        networkClient = new NetworkClient();
    }

    public static synchronized GameSession getInstance() {
        if (instance == null) {
            instance = new GameSession();
        }
        return instance;
    }

    public NetworkClient getNetworkClient() {
        return networkClient;
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public void setGameMap(GameMap gameMap) {
        this.gameMap = gameMap;
    }

    public Player getLocalPlayer() {
        return localPlayer;
    }

    public void setLocalPlayer(Player localPlayer) {
        this.localPlayer = localPlayer;
    }
}
