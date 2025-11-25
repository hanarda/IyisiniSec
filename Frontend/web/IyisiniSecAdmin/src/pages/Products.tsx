import React, { useState } from "react";
import { useGetProductsQuery } from "../app/productApi";
import ProductModal from "../components/product/ProductModal";

const staticProducts = [
  {
    id: "1",
    barcode: "1234567890123",
    productName: "Çikolatalı Gofret",
    price: 13.95,
    brandId: "b1",
    categoryId: "c1",
    isFinal: true,
    ingredients: [
      { name: "Şeker", percentage: 25 },
      { name: "Süt Tozu" },
      { name: "Kakao Kitlesi", eCode: "322" },
    ],
    nutritionFacts: {
      servingSize: "30g",
      perPortion: false,
      calories: 145,
      fat: 7,
      saturatedFat: 4,
      transFat: 0.1,
      carbohydrate: 18,
      sugars: 13,
      fibre: 2,
      protein: 1.5,
      extraFields: { "Tuz": "0,15g", "Potasyum": "42mg" }
    }
  },
  {
    id: "2",
    barcode: "9876543210987",
    productName: "Fıstıklı Tablet Çikolata",
    price: 25.50,
    brandId: "b2",
    categoryId: "c1",
    isFinal: false,
    ingredients: [
      { name: "Fıstık", percentage: 15 },
      { name: "Kakao Yağı", eCode: "476" },
    ],
    nutritionFacts: {
      servingSize: "40g",
      perPortion: false,
      calories: 210,
      fat: 12,
      saturatedFat: 6,
      transFat: 0,
      carbohydrate: 22,
      sugars: 16,
      fibre: 1,
      protein: 3,
      extraFields: { "Vitamin C": "0.4mg" }
    }
  }
];

const brandOptions = [
  { id: "b1", name: "Nesle" },
  { id: "b2", name: "Eti" },
  { id: "b3", name: "Ülker" },
];

const categoryOptions = [
  { id: "c1", name: "Çikolata" },
  { id: "c2", name: "Bisküvi" },
  { id: "c3", name: "Kuruyemiş" },
];

const ProductsPage = () => {
  const { data: products = [], isLoading, error } = useGetProductsQuery();
  const [expandedId, setExpandedId] = useState<string | null>(null);
  const [openModal, setOpenModal] = useState(false);

  // Statik veri fallback
  const productList = (!isLoading && error) ? staticProducts : products;

  const handleAddProduct = (data: any) => {
    setOpenModal(false);
    // Burada RTK mutation ile submit edebilirsin
  };

  const handleDelete = (id: string) => {
    if (confirm("Bu ürünü silmek istediğinizden emin misiniz?")) {
      // Delete mutation buraya gelecek
      console.log("Delete product:", id);
    }
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-text/60">Yükleniyor...</div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-semibold text-text">Ürünler</h1>
        <p className="text-text/60 mt-1">Ürünleri yönetin, detaylarını görüntüleyin ve düzenleyin.</p>
      </div>

      {/* Main Card */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        {/* Card Header */}
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <div>
            <h2 className="text-xl font-semibold text-text">Tüm Ürünler</h2>
            <p className="text-sm text-text/60 mt-1">Toplam {productList.length} ürün</p>
          </div>
          <button
            className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium"
            onClick={() => setOpenModal(true)}
          >
            + Ürün Ekle
          </button>
        </div>

        {/* Table */}
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-neutral/50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Barcode
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Ürün Adı
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Fiyat
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Marka
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Kategori
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Durum
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  İşlemler
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-primary/10">
              {productList.map((product) => (
                <React.Fragment key={product.id}>
                  <tr className="hover:bg-neutral/30 transition-colors">
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/80 font-mono">
                      {product.barcode}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-text">{product.productName}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                      {product.price ? `₺${product.price.toFixed(2)}` : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                      {product.brandId}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                      {product.categoryId}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`px-3 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                          product.isFinal
                            ? 'bg-[#52796F]/20 text-[#52796F]'
                            : 'bg-accent/20 text-accent'
                        }`}
                      >
                        {product.isFinal ? 'Onaylı' : 'Beklemede'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm">
                      <div className="flex items-center gap-2">
                        <button
                          onClick={() => setExpandedId(expandedId === product.id ? null : product.id)}
                          className="p-2 text-primary hover:bg-primary/10 rounded-md transition-colors"
                          title="Detayları Göster"
                        >
                          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                          </svg>
                        </button>
                        <button
                          className="p-2 text-primary hover:bg-primary/10 rounded-md transition-colors"
                          title="Düzenle"
                        >
                          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                          </svg>
                        </button>
                        <button
                          onClick={() => handleDelete(product.id)}
                          className="p-2 text-red-500 hover:bg-red-50 rounded-md transition-colors"
                          title="Sil"
                        >
                          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                          </svg>
                        </button>
                      </div>
                    </td>
                  </tr>
                  {expandedId === product.id && (
                    <tr>
                      <td colSpan={7} className="bg-neutral/20 px-6 py-6">
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                          {/* Sol: İçindekiler */}
                          <div className="bg-white rounded-lg p-4 border border-primary/10">
                            <h4 className="text-md font-semibold mb-3 text-text flex items-center gap-2">
                              <svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
                              </svg>
                              İçindekiler / Ingredients
                            </h4>
                            {(product.ingredients?.length ?? 0) > 0 ? (
                              <ul className="space-y-2">
                                {product.ingredients!.map((ing, idx) => (
                                  <li key={idx} className="flex items-start gap-2 text-sm text-text/80">
                                    <span className="text-primary mt-1">•</span>
                                    <span>
                                      <span className="font-medium">{ing.name}</span>
                                      {ing.eCode && <span className="text-text/60"> (E{ing.eCode})</span>}
                                      {typeof ing.percentage === 'number' && (
                                        <span className="text-primary font-semibold"> - %{ing.percentage}</span>
                                      )}
                                    </span>
                                  </li>
                                ))}
                              </ul>
                            ) : (
                              <div className="text-text/40 text-sm">Bilgi yok</div>
                            )}
                          </div>

                          {/* Sağ: Besin Değerleri */}
                          <div className="bg-white rounded-lg p-4 border border-primary/10">
                            <h4 className="text-md font-semibold mb-3 text-text flex items-center gap-2">
                              <svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                              </svg>
                              Besin Değerleri / Nutrition Facts
                            </h4>
                            {product.nutritionFacts ? (
                              <div className="space-y-2 text-sm">
                                <div className="flex justify-between py-1 border-b border-primary/10">
                                  <span className="text-text/70">Servis Boyutu:</span>
                                  <span className="font-medium text-text">{product.nutritionFacts.servingSize}</span>
                                </div>
                                <div className="flex justify-between py-1">
                                  <span className="text-text/70">Kalori:</span>
                                  <span className="font-medium text-text">{product.nutritionFacts.calories} kcal</span>
                                </div>
                                <div className="flex justify-between py-1">
                                  <span className="text-text/70">Yağ:</span>
                                  <span className="font-medium text-text">{product.nutritionFacts.fat} g</span>
                                </div>
                                <div className="flex justify-between py-1 pl-4">
                                  <span className="text-text/60 text-xs">Doymuş Yağ:</span>
                                  <span className="text-text/80 text-xs">{product.nutritionFacts.saturatedFat} g</span>
                                </div>
                                <div className="flex justify-between py-1 pl-4">
                                  <span className="text-text/60 text-xs">Trans Yağ:</span>
                                  <span className="text-text/80 text-xs">{product.nutritionFacts.transFat} g</span>
                                </div>
                                <div className="flex justify-between py-1">
                                  <span className="text-text/70">Karbonhidrat:</span>
                                  <span className="font-medium text-text">{product.nutritionFacts.carbohydrate} g</span>
                                </div>
                                <div className="flex justify-between py-1 pl-4">
                                  <span className="text-text/60 text-xs">Şeker:</span>
                                  <span className="text-text/80 text-xs">{product.nutritionFacts.sugars} g</span>
                                </div>
                                <div className="flex justify-between py-1">
                                  <span className="text-text/70">Lif:</span>
                                  <span className="font-medium text-text">{product.nutritionFacts.fibre} g</span>
                                </div>
                                <div className="flex justify-between py-1">
                                  <span className="text-text/70">Protein:</span>
                                  <span className="font-medium text-text">{product.nutritionFacts.protein} g</span>
                                </div>
                                {product.nutritionFacts.extraFields && Object.keys(product.nutritionFacts.extraFields).length > 0 && (
                                  <div className="mt-3 pt-3 border-t border-primary/10">
                                    <div className="font-semibold text-xs text-text/70 mb-2">Ekstra Besin Bilgileri:</div>
                                    {Object.entries(product.nutritionFacts.extraFields).map(([key, value]) => (
                                      <div key={key} className="flex justify-between py-1">
                                        <span className="text-text/60 text-xs">{key}:</span>
                                        <span className="text-text/80 text-xs">{String(value)}</span>
                                      </div>
                                    ))}
                                  </div>
                                )}
                              </div>
                            ) : (
                              <div className="text-text/40 text-sm">Bilgi yok</div>
                            )}
                          </div>
                        </div>
                      </td>
                    </tr>
                  )}
                </React.Fragment>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <ProductModal
        open={openModal}
        onClose={() => setOpenModal(false)}
        onSubmit={handleAddProduct}
        brandOptions={brandOptions}
        categoryOptions={categoryOptions}
      />
    </div>
  );
};

export default ProductsPage;
