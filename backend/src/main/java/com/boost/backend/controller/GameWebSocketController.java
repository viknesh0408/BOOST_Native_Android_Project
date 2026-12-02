package com.boost.backend.controller;

import com.boost.backend.dto.PlayerActionRequest;
import com.boost.backend.dto.VoicePacketDto;
import com.boost.backend.service.RoomManagerService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class GameWebSocketController {

    private final RoomManagerService roomManager;

    public GameWebSocketController(RoomManagerService roomManager) {
        this.roomManager = roomManager;
    }

    @MessageMapping("/room/{code}/pass-card")
    public void handlePassCard(@DestinationVariable String code, @Payload PlayerActionRequest request) {
        roomManager.passCard(code, request.getSessionToken(), request.getCardId(), request.isPassBoostToken());
    }

    @MessageMapping("/room/{code}/boost")
    public void handleDeclareBoost(@DestinationVariable String code, @Payload PlayerActionRequest request) {
        roomManager.declareBoost(code, request.getSessionToken());
    }

    @MessageMapping("/room/{code}/stack-hand")
    public void handleStackHand(@DestinationVariable String code, @Payload PlayerActionRequest request) {
        roomManager.submitHandStack(code, request.getSessionToken());
    }

    @MessageMapping("/room/{code}/ready")
    public void handleReady(@DestinationVariable String code, @Payload PlayerActionRequest request) {
        roomManager.setReady(code, request.getSessionToken(), true);
    }

    @MessageMapping("/room/{code}/voice")
    public void handleVoice(@DestinationVariable String code, @Payload VoicePacketDto packet) {
        roomManager.relayVoicePacket(code, packet);
    }
}
