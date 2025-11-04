import React from "react";

type Props = {
  open: boolean;
  onClose: () => void;
};

const CategoryModal: React.FC<Props> = ({ open, onClose }) => {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex justify-center items-center bg-black/40 transition-opacity duration-200 animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg p-6 w-full max-w-md shadow animate-modal-in relative"
        onClick={e => e.stopPropagation()}
      >
        <h3 className="text-lg font-semibold mb-4">Yeni Kategori Ekle</h3>
        <form>
          <label className="block mb-2">
            <span className="text-gray-700">Kategori Adı</span>
            <input type="text" className="mt-1 block w-full p-2 border rounded" required />
          </label>
          <label className="block mb-2">
            <span className="text-gray-700">Üst Kategori ID (isteğe bağlı)</span>
            <input type="text" className="mt-1 block w-full p-2 border rounded" />
          </label>
          <label className="block mb-2">
            <span className="text-gray-700">Görsel URL (isteğe bağlı)</span>
            <input type="url" className="mt-1 block w-full p-2 border rounded" />
          </label>
          <div className="flex justify-end gap-2 mt-4">
            <button
              type="button"
              className="px-4 py-2 bg-gray-200 rounded"
              onClick={onClose}
            >İptal</button>
            <button type="submit" className="px-4 py-2 bg-teal-600 text-white rounded">Kaydet</button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CategoryModal;
