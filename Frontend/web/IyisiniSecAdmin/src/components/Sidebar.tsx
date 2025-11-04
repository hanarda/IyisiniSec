import React from "react";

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
	{ id: "categories", label: "Categories", href: "/categories", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 7h18M3 12h18M3 17h18" />
		</svg>
	)},
	{ id: "brands", label: "Brands", href: "/brands", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 13V7a2 2 0 00-2-2h-6M4 21v-7a2 2 0 012-2h12" />
		</svg>
	)},
	{ id: "users", label: "Users", href: "#", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a4 4 0 00-3-3.87M9 20H4v-2a4 4 0 013-3.87M12 12a4 4 0 100-8 4 4 0 000 8z" />
		</svg>
	)},
	{ id: "products", label: "Products", href: "/products", icon: (
		<svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
			<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 7l9-4 9 4v10l-9 4-9-4V7z" />
		</svg>
	)},
];

const Sidebar: React.FC<Props> = ({ open = false, onClose }) => {
	return (
		<>
			{/* Desktop sidebar */}
			<aside className="hidden md:flex md:w-64 md:flex-col md:fixed md:inset-y-0 bg-[#ECE2D0] border-r border-primary/20 shadow-sm">
				<div className="flex-1 flex flex-col min-h-0">
					<div className="flex items-center h-16 px-4 border-b border-primary/20">
						<div className="text-lg font-semibold text-text">Admin Paneli</div>
					</div>
					<nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
						{items.map((it) => (
							<a
								key={it.id}
								href={it.href}
								className="group flex items-center px-3 py-2 text-sm font-medium rounded-md text-text hover:bg-primary/10 hover:text-primary transition-colors"
							>
								<span className="mr-3">{it.icon}</span>
								<span>{it.label}</span>
							</a>
						))}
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
							aria-label="Close sidebar"
						>
							<svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
								<path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
							</svg>
						</button>
					</div>
					<nav className="px-3 py-4 space-y-1">
						{items.map((it) => (
							<a
								key={it.id}
								href={it.href}
								onClick={onClose}
								className="group flex items-center px-3 py-2 text-sm font-medium rounded-md text-text hover:bg-primary/10 hover:text-primary transition-colors"
							>
								<span className="mr-3">{it.icon}</span>
								<span>{it.label}</span>
							</a>
						))}
					</nav>
				</aside>
			</div>
		</>
	);
};

export default Sidebar;
