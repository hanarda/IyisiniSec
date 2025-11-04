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
    // console.log('Yeni ürün:', data);
  };

  if (isLoading) return <div>Yükleniyor...</div>;

  return (
    <div className="bg-white rounded-lg shadow p-4">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-xl font-semibold">Ürünler</h2>
        <button
          className="bg-teal-600 text-white rounded px-4 py-2 hover:bg-teal-700 transition"
          onClick={() => setOpenModal(true)}
        >
          + Ürün Ekle
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Barcode</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Ürün Adı</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Fiyat</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Marka ID</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Kategori ID</th>
              <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Onaylı</th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {productList.map((product) => (
              <React.Fragment key={product.id}>
                <tr
                  className="cursor-pointer hover:bg-gray-50 transition"
                  onClick={() => setExpandedId(expandedId === product.id ? null : product.id)}
                >
                  <td className="px-4 py-4 whitespace-nowrap">{product.barcode}</td>
                  <td className="px-4 py-4 whitespace-nowrap">{product.productName}</td>
                  <td className="px-4 py-4 whitespace-nowrap">{product.price ?? '-'}</td>
                  <td className="px-4 py-4 whitespace-nowrap">{product.brandId}</td>
                  <td className="px-4 py-4 whitespace-nowrap">{product.categoryId}</td>
                  <td className="px-4 py-4 whitespace-nowrap">{product.isFinal ? 'Evet' : 'Hayır'}</td>
                </tr>
                {expandedId === product.id && (
                  <tr>
                    <td colSpan={6} className="bg-gray-50 px-6 py-6">
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {/* Sol: Ingredientler */}
                        <div>
                          <h4 className="text-md font-semibold mb-2">İçindekiler / Ingredients</h4>
                          {(product.ingredients?.length ?? 0) > 0 ? (
                            <ul className="list-disc pl-5">
                              {product.ingredients!.map((ing, idx) => (
                                <li key={idx}>
                                  {ing.name}
                                  {ing.eCode ? ` (E${ing.eCode})` : ''}
                                  {typeof ing.percentage === 'number' &&
                                    ` - %${ing.percentage}`}
                                </li>
                              ))}
                            </ul>
                          ) : (
                            <div className="text-gray-400">Bilgi yok</div>
                          )}
                        </div>
                        {/* Sağ: Nutrition Facts */}
                        <div>
                          <h4 className="text-md font-semibold mb-2">Besin Değerleri / Nutrition Facts</h4>
                          {product.nutritionFacts ? (
                            <div className="space-y-1">
                              <div>Servis Boyutu: {product.nutritionFacts.servingSize}</div>
                              <div>Kalori: {product.nutritionFacts.calories} kcal</div>
                              <div>Yağ: {product.nutritionFacts.fat} g</div>
                              <div>Doymuş Yağ: {product.nutritionFacts.saturatedFat} g</div>
                              <div>Trans Yağ: {product.nutritionFacts.transFat} g</div>
                              <div>Karbonhidrat: {product.nutritionFacts.carbohydrate} g</div>
                              <div>Şeker: {product.nutritionFacts.sugars} g</div>
                              <div>Lif: {product.nutritionFacts.fibre} g</div>
                              <div>Protein: {product.nutritionFacts.protein} g</div>
                              {/* Extra Fields */}
                              {product.nutritionFacts.extraFields && Object.keys(product.nutritionFacts.extraFields).length > 0 && (
                                <div className="mt-2">
                                  <div className="font-semibold">Ekstra Besin Bilgileri:</div>
                                  <ul className="list-disc pl-5">
                                    {Object.entries(product.nutritionFacts.extraFields).map(([key, value]) => (
                                      <li key={key}>{key}: {String(value)}</li>
                                    ))}
                                  </ul>
                                </div>
                              )}
                            </div>
                          ) : (
                            <div className="text-gray-400">Bilgi yok</div>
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
