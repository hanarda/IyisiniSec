import React, { useState } from "react";
import CategoryModal from "../components/category/CategoryModal";

const CategoriesPage = () => {
  // Paging, veri ve modal state'leri
  const [openModal, setOpenModal] = useState(false);

  const [data, setData] = useState([
    { id: 1, categoryName: "Beyaz Eşya", parentId: null, imageUrl: "" },
    { id: 2, categoryName: "Elektronik", parentId: null, imageUrl: "" },
    { id: 3, categoryName: "Telefon", parentId: 2, imageUrl: "" },
  ]);

  // Sayfalama için state
  const [page, setPage] = useState(1);
  const [pageSize] = useState(10);

  return (
    <div className="bg-white rounded-lg shadow p-4">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-xl font-semibold">Kategoriler</h2>
        <button
          className="bg-teal-600 text-white rounded px-4 py-2 hover:bg-teal-700 transition"
          onClick={() => setOpenModal(true)}
        >
          + Kategori Ekle
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Kategori Adı</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Üst Kategori</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Görsel</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {data.slice((page-1)*pageSize, page*pageSize).map((row) => (
              <tr key={row.id}>
                <td className="px-4 py-4 whitespace-nowrap">{row.id}</td>
                <td className="px-4 py-4 whitespace-nowrap">{row.categoryName}</td>
                <td className="px-4 py-4 whitespace-nowrap">{row.parentId ? row.parentId : "-"}</td>
                <td className="px-4 py-4 whitespace-nowrap">{row.imageUrl ? <img src={row.imageUrl} alt="görsel" className="w-10 h-10 object-cover rounded"/> : "-"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {/* Paging kontrolü */}
      <div className="flex justify-end gap-2 mt-4">
        <button
          disabled={page === 1}
          className="px-3 py-1 bg-gray-200 rounded disabled:opacity-50"
          onClick={() => setPage(p => Math.max(p-1, 1))}
        >Geri</button>
        <button
          disabled={page * pageSize >= data.length}
          className="px-3 py-1 bg-gray-200 rounded disabled:opacity-50"
          onClick={() => setPage(p => p+1)}
        >İleri</button>
      </div>
      {/* Modal ayrı bileşenden geliyor */}
      <CategoryModal open={openModal} onClose={() => setOpenModal(false)} />
    </div>
  );
};

export default CategoriesPage;
