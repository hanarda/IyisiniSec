import React, { useState } from "react";
import { useCreateBrandMutation } from "../../app/brandApi";

type Props = {
  open: boolean;
  onClose: () => void;
};

const BrandModal: React.FC<Props> = ({ open, onClose }) => {
  const [brandName, setBrandName] = useState("");
  const [createBrand, { isLoading, error }] = useCreateBrandMutation();

  console.log("[DEBUG] VITE_API_URL:", import.meta.env.VITE_API_URL);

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
      className="fixed inset-0 z-50 flex justify-center items-center bg-black/40 transition-opacity duration-200 animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg p-6 w-full max-w-md shadow animate-modal-in relative"
        onClick={e => e.stopPropagation()}
      >
        <h3 className="text-lg font-semibold mb-4">Yeni Marka Ekle</h3>
        <form onSubmit={handleSubmit}>
          <label className="block mb-2">
            <span className="text-gray-700">Marka Adı</span>
            <input type="text" className="mt-1 block w-full p-2 border rounded" required value={brandName} onChange={e => setBrandName(e.target.value)} />
          </label>
          {errorMessage && <div className="text-red-500 text-sm mb-2">{errorMessage}</div>}
          <div className="flex justify-end gap-2 mt-4">
            <button type="button" className="px-4 py-2 bg-gray-200 rounded" onClick={onClose} disabled={isLoading}>İptal</button>
            <button type="submit" className="px-4 py-2 bg-teal-600 text-white rounded" disabled={isLoading}>
              {isLoading ? "Kaydediliyor..." : "Kaydet"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default BrandModal;
