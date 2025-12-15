import { useEffect, useRef, useCallback } from 'react';

export interface WebSocketNotification {
  type: string;
  isSuccess: boolean;
  message: string;
}

interface UseNotificationWebSocketOptions {
  onNotification: (notification: WebSocketNotification) => void;
  reconnectInterval?: number;
}

export const useNotificationWebSocket = ({
  onNotification,
  reconnectInterval = 5000,
}: UseNotificationWebSocketOptions) => {
  const wsRef = useRef<WebSocket | null>(null);
  const reconnectTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  const connect = useCallback(() => {
    // Clear any existing reconnect timeout
    if (reconnectTimeoutRef.current) {
      clearTimeout(reconnectTimeoutRef.current);
      reconnectTimeoutRef.current = null;
    }

    // Close existing connection if any
    if (wsRef.current) {
      wsRef.current.close();
    }

    // Use wss for https, ws for http
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//localhost:8080/api/notifications/ws/admin`;

    console.log('[WebSocket] Connecting to:', wsUrl);
    const ws = new WebSocket(wsUrl);

    ws.onopen = () => {
      console.log('[WebSocket] Connected successfully');
    };

    ws.onmessage = (event) => {
      try {
        const notification: WebSocketNotification = JSON.parse(event.data);
        console.log('[WebSocket] Received notification:', notification);
        onNotification(notification);
      } catch (error) {
        console.error('[WebSocket] Failed to parse message:', error);
      }
    };

    ws.onerror = (error) => {
      console.error('[WebSocket] Error:', error);
    };

    ws.onclose = (event) => {
      console.log('[WebSocket] Connection closed, code:', event.code);
      
      // Attempt to reconnect after delay
      reconnectTimeoutRef.current = setTimeout(() => {
        console.log('[WebSocket] Attempting to reconnect...');
        connect();
      }, reconnectInterval);
    };

    wsRef.current = ws;
  }, [onNotification, reconnectInterval]);

  useEffect(() => {
    connect();

    return () => {
      // Cleanup on unmount
      if (reconnectTimeoutRef.current) {
        clearTimeout(reconnectTimeoutRef.current);
      }
      if (wsRef.current) {
        wsRef.current.close();
      }
    };
  }, [connect]);

  return {
    reconnect: connect,
    isConnected: wsRef.current?.readyState === WebSocket.OPEN,
  };
};
