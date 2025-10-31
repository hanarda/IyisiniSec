import React from "react"; // Artık useEffect, useRef, useState kullanılmadığı için bunlar kaldırılabilir.

type Props = {
    title?: string;
    notifications?: number;
    onToggleSidebar?: () => void;
};

const Navbar: React.FC<Props> = ({ title = "Admin", notifications = 0, onToggleSidebar }) => {
    // isMenuOpen state, menuRef ve menuButtonRef artık kullanılmadığı için kaldırıldı.
    // useEffect hook'u da açılır menüye özel olduğu için kaldırıldı.

    return (
        <header className="w-full bg-white/90 backdrop-blur-sm border-b border-primary/20 shadow-sm">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="flex items-center justify-between h-16">
                    {/* Sol taraf */}
                    <div className="flex items-center gap-4">
                        {/* Mobile hamburger */}
                        <button
                            aria-label="Open sidebar"
                            onClick={onToggleSidebar}
                            className="md:hidden p-2 rounded-md text-primary hover:bg-primary/10 transition"
                        >
                            <svg
                                className="w-6 h-6"
                                fill="none"
                                stroke="currentColor"
                                viewBox="0 0 24 24"
                                xmlns="http://www.w3.org/2000/svg"
                            >
                                <path
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                    strokeWidth={2}
                                    d="M4 6h16M4 12h16M4 18h16"
                                />
                            </svg>
                        </button>

                        {/* Logo */}
                        <div className="flex items-center gap-3">
                            <div className="w-10 h-10 flex items-center justify-center rounded-md bg-gradient-to-br from-[#52796F] to-[#354F52] text-white font-semibold shadow-md drop-shadow-sm">
                                IS
                            </div>
                            <h1 className="text-lg font-medium text-text">{title}</h1>
                        </div>
                    </div>

                    {/* Sağ taraf */}
                    <div className="flex items-center gap-4">
                        {/* Notifications */}
                        <button
                            aria-label="Notifications"
                            className="relative p-2 rounded-md text-primary hover:bg-secondary/20 transition"
                        >
                            <svg
                                className="w-6 h-6"
                                fill="none"
                                stroke="currentColor"
                                viewBox="0 0 24 24"
                                xmlns="http://www.w3.org/2000/svg"
                            >
                                <path
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                    strokeWidth={2}
                                    d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6 6 0 10-12 0v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
                                />
                            </svg>

                            {notifications > 0 && (
                                <span className="absolute -top-1 -right-1 inline-flex items-center justify-center px-1.5 py-0.5 text-xs font-semibold leading-none text-black rounded-full bg-accent shadow-md">
                                    {notifications}
                                </span>
                            )}
                        </button>

                        {/* Yeni ikonlar: Profil, Ayarlar, Logout */}
                        {/* Profil İkonu */}
                        <a
                            href="#" // Gerçek profil sayfanızın linki
                            aria-label="Profile"
                            className="p-2 rounded-md text-primary hover:bg-secondary/20 transition"
                        >
                            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                            </svg>
                        </a>

                        {/* Ayarlar İkonu */}
                        <a
                            href="#" // Gerçek ayarlar sayfanızın linki
                            aria-label="Settings"
                            className="p-2 rounded-md text-primary hover:bg-secondary/20 transition"
                        >
                            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                            </svg>
                        </a>

                        {/* Çıkış (Logout) İkonu */}
                        <button
                            onClick={() => alert('Logging out')} // Çıkış fonksiyonunuzu buraya entegre edin
                            aria-label="Logout"
                            className="p-2 rounded-md text-primary hover:bg-secondary/20 transition"
                        >
                            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                            </svg>
                        </button>
                    </div>
                </div>
            </div>
        </header>
    );
};

export default Navbar;