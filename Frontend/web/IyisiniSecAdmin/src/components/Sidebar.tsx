import React from "react";
import { useLocation } from "react-router-dom";

type Item = {
	id: string;
	label: string;
	href?: string;
	icon?: React.ReactNode;
};

type Props = {
	open?: boolean;
	onClose?: () => void;
};

const items: Item[] = [
	{ id: "dashboard", label: "Anasayfa", href: "/", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
		</svg>
	)},
	{ id: "categories", label: "Kategoriler", href: "/categories", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" />
		</svg>
	)},
	{ id: "brands", label: "Markalar", href: "/brands", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
		</svg>
	)},
	{ id: "products", label: "Ürünler", href: "/products", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
		</svg>
	)},
	{ id: "bulk-operations", label: "Toplu İşlemler", href: "/bulk-operations", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
		</svg>
	)},
	{ id: "users", label: "Kullanıcılar", href: "/users", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
		</svg>
	)},
	{ id: "dietary-preferences", label: "Diyet Tercihleri", href: "/preferences/dietary", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
		</svg>
	)},
];

const Sidebar: React.FC<Props> = ({ open = false, onClose }) => {
	const location = useLocation();

	return (
		<>
			{/* Desktop sidebar */}
			<aside className="hidden md:flex md:w-64 md:flex-col md:fixed md:inset-y-0 bg-[#ECE2D0] border-r border-primary/20 shadow-sm">
				<div className="flex-1 flex flex-col min-h-0">
					<div className="flex items-center h-16 px-4 border-b border-primary/20">
						<div className="text-lg font-semibold text-text">Admin Paneli</div>
					</div>
					<nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
						{items.map((it) => {
							const isActive = location.pathname === it.href;
							return (
								<a
									key={it.id}
									href={it.href}
									className={`group flex items-center px-3 py-2 text-sm font-medium rounded-md transition-colors ${
										isActive 
											? 'bg-[#52796F] text-white' 
											: 'text-text hover:bg-primary/10 hover:text-primary'
									}`}
								>
									<span className="mr-3">{it.icon}</span>
									<span>{it.label}</span>
								</a>
							);
						})}
					</nav>
				</div>
			</aside>

			{/* Mobile sidebar */}
			<div className={`md:hidden ${open ? "fixed inset-0 z-30" : "hidden"}`} aria-hidden={!open}>
				<div className="absolute inset-0 bg-black/40" onClick={onClose} />
				<aside className="absolute inset-y-0 left-0 w-64 bg-[#ECE2D0] border-r border-primary/20 shadow-xl">
					<div className="flex items-center justify-between h-16 px-4 border-b border-primary/20">
						<div className="text-lg font-semibold text-text">Panel</div>
						<button
							onClick={onClose}
							className="p-2 rounded-md text-text hover:bg-primary/10"
							aria-label="Menüyü kapat"
						>
							<svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
								<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
							</svg>
						</button>
					</div>
					<nav className="px-3 py-4 space-y-1">
						{items.map((it) => {
							const isActive = location.pathname === it.href;
							return (
								<a
									key={it.id}
									href={it.href}
									onClick={onClose}
									className={`group flex items-center px-3 py-2 text-sm font-medium rounded-md transition-colors ${
										isActive 
											? 'bg-[#52796F] text-white' 
											: 'text-text hover:bg-primary/10 hover:text-primary'
									}`}
								>
									<span className="mr-3">{it.icon}</span>
									<span>{it.label}</span>
								</a>
							);
						})}
					</nav>
				</aside>
			</div>
		</>
	);
};

export default Sidebar;
