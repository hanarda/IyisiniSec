import React, { useState, useCallback } from 'react';
import { useNotificationWebSocket } from '../hooks/useNotificationWebSocket';
import type { WebSocketNotification } from '../hooks/useNotificationWebSocket';

interface Toast {
  id: string;
  type: string;
  isSuccess: boolean;
  message: string;
  isMinimized: boolean;
  timestamp: Date;
}

const ToastNotification: React.FC = () => {
  const [toasts, setToasts] = useState<Toast[]>([]);

  const handleNotification = useCallback((notification: WebSocketNotification) => {
    const newToast: Toast = {
      id: `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
      type: notification.type,
      isSuccess: notification.isSuccess,
      message: notification.message,
      isMinimized: false,
      timestamp: new Date(),
    };

    setToasts((prev) => [...prev, newToast]);
  }, []);

  useNotificationWebSocket({
    onNotification: handleNotification,
  });

  const handleMinimize = (id: string) => {
    setToasts((prev) =>
      prev.map((toast) =>
        toast.id === id ? { ...toast, isMinimized: true } : toast
      )
    );
  };

  const handleExpand = (id: string) => {
    setToasts((prev) =>
      prev.map((toast) =>
        toast.id === id ? { ...toast, isMinimized: false } : toast
      )
    );
  };

  const handleRemove = (id: string) => {
    setToasts((prev) => prev.filter((toast) => toast.id !== id));
  };

  const getTypeLabel = (type: string): string => {
    switch (type) {
      case 'csv_processed':
        return 'CSV İşlemi';
      default:
        return 'Bildirim';
    }
  };

  const formatTime = (date: Date): string => {
    return date.toLocaleTimeString('tr-TR', {
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div className="fixed bottom-4 right-4 z-[9999] flex flex-col gap-3 max-w-md">
      {toasts.map((toast) => (
        <div
          key={toast.id}
          style={{
            animation: 'slideInRight 0.3s ease-out',
            animationFillMode: 'forwards',
          }}
          className={`
            relative overflow-hidden rounded-xl shadow-2xl backdrop-blur-sm
            transition-all duration-300 ease-in-out
            ${toast.isMinimized ? 'w-14 h-14 cursor-pointer hover:scale-105' : 'w-80'}
            ${toast.isSuccess
              ? 'bg-gradient-to-r from-emerald-500/95 to-green-600/95 border border-emerald-400/30'
              : 'bg-gradient-to-r from-rose-500/95 to-red-600/95 border border-rose-400/30'
            }
          `}
          onClick={() => toast.isMinimized && handleExpand(toast.id)}
        >
          {toast.isMinimized ? (
            /* Minimized State */
            <div className="w-full h-full flex items-center justify-center">
              <span className="text-2xl">
                {toast.isSuccess ? '✓' : '✕'}
              </span>
            </div>
          ) : (
            /* Expanded State */
            <div className="p-4">
              {/* Header */}
              <div className="flex items-start justify-between mb-2">
                <div className="flex items-center gap-2">
                  <span className={`
                    inline-flex items-center justify-center w-7 h-7 rounded-full text-sm font-bold
                    ${toast.isSuccess ? 'bg-white/20' : 'bg-white/20'}
                  `}>
                    {toast.isSuccess ? '✓' : '✕'}
                  </span>
                  <div>
                    <span className="text-sm font-semibold text-white/90">
                      {getTypeLabel(toast.type)}
                    </span>
                    <span className="text-xs text-white/60 ml-2">
                      {formatTime(toast.timestamp)}
                    </span>
                  </div>
                </div>
                
                {/* Action Buttons */}
                <div className="flex items-center gap-1">
                  <button
                    onClick={(e) => {
                      e.stopPropagation();
                      handleMinimize(toast.id);
                    }}
                    className="p-1.5 rounded-lg hover:bg-white/20 transition-colors text-white/80 hover:text-white"
                    title="Küçült"
                  >
                    <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M18 12H6" />
                    </svg>
                  </button>
                  <button
                    onClick={(e) => {
                      e.stopPropagation();
                      handleRemove(toast.id);
                    }}
                    className="p-1.5 rounded-lg hover:bg-white/20 transition-colors text-white/80 hover:text-white"
                    title="Kapat"
                  >
                    <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                </div>
              </div>

              {/* Message */}
              <div className="mt-2">
                <p className="text-sm text-white leading-relaxed">
                  {toast.message}
                </p>
              </div>

              {/* Status Badge */}
              <div className="mt-3 flex items-center gap-2">
                <span className={`
                  inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium
                  ${toast.isSuccess
                    ? 'bg-white/20 text-white'
                    : 'bg-white/20 text-white'
                  }
                `}>
                  {toast.isSuccess ? '🎉 Başarılı' : '⚠️ Hata'}
                </span>
              </div>

              {/* Decorative element */}
              <div className={`
                absolute -bottom-4 -right-4 w-24 h-24 rounded-full opacity-20
                ${toast.isSuccess ? 'bg-white' : 'bg-white'}
              `} />
            </div>
          )}

          {/* Progress/Pulse indicator for minimized */}
          {toast.isMinimized && (
            <div className="absolute inset-0 rounded-xl animate-pulse opacity-20 bg-white pointer-events-none" />
          )}
        </div>
      ))}

      {/* Styles for animation */}
      <style>{`
        @keyframes slideInRight {
          0% {
            opacity: 0;
            transform: translateX(100%);
          }
          100% {
            opacity: 1;
            transform: translateX(0);
          }
        }
      `}</style>
    </div>
  );
};

export default ToastNotification;
