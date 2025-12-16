import React, { useState, useEffect } from "react";
import type { ProductVariant } from "../../app/productApi";

interface Props {
  open: boolean;
  onClose: () => void;
  onSubmit: (data: { barcode: string; weights: string; price?: number }) => void;
  editingVariant?: ProductVariant | null;
  productName?: string;
}

const VariantModal: React.FC<Props> = ({ open, onClose, onSubmit, editingVariant, productName }) => {
  const [barcode, setBarcode] = useState("");
  const [weights, setWeights] = useState("");
  const [price, setPrice] = useState<string>("");

  useEffect(() => {
    if (editingVariant) {
      setBarcode(editingVariant.barcode || "");
      setWeights(editingVariant.weights || "");
      setPrice(editingVariant.price?.toString() || "");
    } else {
      setBarcode("");
      setWeights("");
      setPrice("");
    }
  }, [editingVariant, open]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!barcode.trim()) {
      alert("Barkod alanı zorunludur.");
      return;
    }
    onSubmit({
      barcode: barcode.trim(),
      weights: weights.trim(),
      price: price ? parseFloat(price) : undefined,
    });
  };

  if (!open) return null;

  return (
    <div className="fixed inset-0 z-[100] flex items-center justify-center bg-black/40 animate-fade-in">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-md mx-4 animate-modal-in">
        {/* Header */}
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <div>
            <h2 className="text-xl font-semibold text-text">
              {editingVariant ? "Varyant Düzenle" : "Barkod Ekle"}
            </h2>
            {productName && (
              <p className="text-sm text-text/60 mt-1">{productName}</p>
            )}
          </div>
          <button
            onClick={onClose}
            className="p-2 hover:bg-neutral rounded-lg transition-colors"
          >
            <svg className="w-5 h-5 text-text/70" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {/* Barcode */}
          <div>
            <label className="block text-sm font-medium text-text/80 mb-1.5">
              Barkod <span className="text-red-500">*</span>
            </label>
            <input
              type="text"
              value={barcode}
              onChange={(e) => setBarcode(e.target.value)}
              placeholder="8690000000000"
              className="w-full px-4 py-2.5 border border-primary/20 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary transition-all font-mono"
              required
            />
          </div>

          {/* Weights */}
          <div>
            <label className="block text-sm font-medium text-text/80 mb-1.5">
              Ağırlık / Gramaj
            </label>
            <input
              type="text"
              value={weights}
              onChange={(e) => setWeights(e.target.value)}
              placeholder="500g, 1kg, 250ml"
              className="w-full px-4 py-2.5 border border-primary/20 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary transition-all"
            />
            <p className="text-xs text-text/50 mt-1">Ürün ağırlığı veya hacmi</p>
          </div>

          {/* Price */}
          <div>
            <label className="block text-sm font-medium text-text/80 mb-1.5">
              Fiyat (₺)
            </label>
            <input
              type="number"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              placeholder="0.00"
              step="0.01"
              min="0"
              className="w-full px-4 py-2.5 border border-primary/20 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/30 focus:border-primary transition-all"
            />
          </div>

          {/* Actions */}
          <div className="flex gap-3 pt-4">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 px-4 py-2.5 border border-primary/20 text-text/70 rounded-lg hover:bg-neutral transition-colors font-medium"
            >
              İptal
            </button>
            <button
              type="submit"
              className="flex-1 px-4 py-2.5 bg-[#52796F] text-white rounded-lg hover:bg-[#3d5a52] transition-colors font-medium shadow-sm"
            >
              {editingVariant ? "Güncelle" : "Ekle"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default VariantModal;
