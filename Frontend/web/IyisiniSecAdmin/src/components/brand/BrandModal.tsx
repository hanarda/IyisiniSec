import React, { useState } from "react";
import { useCreateBrandMutation } from "../../app/brandApi";

type Props = {
  open: boolean;
  onClose: () => void;
};

const BrandModal: React.FC<Props> = ({ open, onClose }) => {
  const [brandName, setBrandName] = useState("");
  const [createBrand, { isLoading, error }] = useCreateBrandMutation();

  if (!open) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await createBrand({ brandName }).unwrap();
      setBrandName("");
      onClose();
    } catch (err: any) {
      // RTK Query hataları zaten error objesinde tutulur
    }
  };

  const errorMessage = error ? (error as any).data?.message || "Bir hata oluştu" : null;

  return (
    <div
      className="fixed inset-0 z-50 flex justify-center items-center bg-black/30 transition-opacity duration-200 animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg p-6 w-full max-w-md shadow-lg animate-modal-in relative border border-primary/10"
        onClick={e => e.stopPropagation()}
      >
        {/* Close Button */}
        <button
          onClick={onClose}
          className="absolute top-4 right-4 p-1 text-text/50 hover:text-text hover:bg-neutral/50 rounded-md transition-colors"
          aria-label="Close"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        <h3 className="text-xl font-semibold mb-6 text-text">Yeni Marka Ekle</h3>
        
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block mb-2">
              <span className="text-sm font-medium text-text">Marka Adı</span>
              <input
                type="text"
                className="mt-1 block w-full px-3 py-2 border border-primary/20 rounded-md focus:outline-none focus:ring-2 focus:ring-[#52796F] focus:border-transparent transition-colors"
                required
                value={brandName}
                onChange={e => setBrandName(e.target.value)}
                placeholder="Marka adını girin"
              />
            </label>
          </div>

          {errorMessage && (
            <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-md text-sm">
              {errorMessage}
            </div>
          )}

          <div className="flex justify-end gap-3 mt-6 pt-4 border-t border-primary/10">
            <button
              type="button"
              className="px-4 py-2 bg-neutral/50 text-text rounded-md hover:bg-neutral/70 transition-colors font-medium"
              onClick={onClose}
              disabled={isLoading}
            >
              İptal
            </button>
            <button
              type="submit"
              className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium disabled:opacity-50 disabled:cursor-not-allowed"
              disabled={isLoading}
            >
              {isLoading ? "Kaydediliyor..." : "Kaydet"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default BrandModal;
