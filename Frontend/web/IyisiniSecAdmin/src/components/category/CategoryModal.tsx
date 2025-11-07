import React, { useState } from "react";
import { useCreateCategoryMutation } from "../../app/categoryApi";

type Props = {
  open: boolean;
  onClose: () => void;
};

const CategoryModal: React.FC<Props> = ({ open, onClose }) => {
  const [name, setName] = useState("");
  const [parentId, setParentId] = useState("");
  const [imageUrl, setImageUrl] = useState("");
  const [createCategory, { isLoading, error }] = useCreateCategoryMutation();

  if (!open) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await createCategory({
        categoryName: name,
        parentId: parentId || null,
        imageUrl: imageUrl || null
      }).unwrap();
      setName("");
      setParentId("");
      setImageUrl("");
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
        <h3 className="text-lg font-semibold mb-4">Yeni Kategori Ekle</h3>
        <form onSubmit={handleSubmit}>
          <label className="block mb-2">
            <span className="text-gray-700">Kategori Adı</span>
            <input type="text" className="mt-1 block w-full p-2 border rounded" required value={name} onChange={e => setName(e.target.value)} />
          </label>
          <label className="block mb-2">
            <span className="text-gray-700">Üst Kategori ID (isteğe bağlı)</span>
            <input type="text" className="mt-1 block w-full p-2 border rounded" value={parentId} onChange={e => setParentId(e.target.value)} />
          </label>
          <label className="block mb-2">
            <span className="text-gray-700">Görsel URL (isteğe bağlı)</span>
            <input type="url" className="mt-1 block w-full p-2 border rounded" value={imageUrl} onChange={e => setImageUrl(e.target.value)} />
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

export default CategoryModal;
