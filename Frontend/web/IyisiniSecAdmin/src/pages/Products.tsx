import React, { useState } from "react";
import { 
  useGetProductsQuery, 
  useCreateProductMutation, 
  useGetProductIngredientsAndNutritionQuery,
  useGetProductVariantsQuery,
  useCreateProductVariantMutation,
  useUpdateProductVariantMutation,
  type CreateProductRequest,
  type ProductVariant 
} from "../app/productApi";
import ProductModal from "../components/product/ProductModal";
import VariantModal from "../components/product/VariantModal";

// Variant List Component
const VariantsList = ({ 
  productId, 
  onEditVariant 
}: { 
  productId: string; 
  onEditVariant: (variant: ProductVariant) => void;
}) => {
  const { data: variants, isLoading, error } = useGetProductVariantsQuery(productId);

  if (isLoading) {
    return (
      <div className="flex items-center gap-2 text-text/60 text-sm py-2">
        <svg className="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
          <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
          <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
        </svg>
        Yükleniyor...
      </div>
    );
  }

  if (error) {
    return <div className="text-red-500 text-sm py-2">Varyantlar yüklenemedi.</div>;
  }

  if (!variants || variants.length === 0) {
    return (
      <div className="text-text/50 text-sm py-2 italic">
        Henüz varyant eklenmemiş.
      </div>
    );
  }

  return (
    <div className="space-y-2">
      {variants.map((variant, idx) => (
        <div 
          key={variant.id || idx} 
          className="flex items-center justify-between bg-neutral/30 rounded-lg px-3 py-2 group hover:bg-neutral/50 transition-colors"
        >
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2">
              <svg className="w-4 h-4 text-primary/60" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v1m6 11h2m-6 0h-2v4m0-11v3m0 0h.01M12 12h4.01M16 20h4M4 12h4m12 0h.01M5 8h2a1 1 0 001-1V5a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1zm12 0h2a1 1 0 001-1V5a1 1 0 00-1-1h-2a1 1 0 00-1 1v2a1 1 0 001 1zM5 20h2a1 1 0 001-1v-2a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1z" />
              </svg>
              <span className="font-mono text-sm text-text/80">{variant.barcode}</span>
            </div>
            {variant.weights && (
              <span className="text-xs bg-primary/10 text-primary px-2 py-0.5 rounded">
                {variant.weights}
              </span>
            )}
            {variant.price !== undefined && variant.price !== null && (
              <span className="text-sm font-medium text-[#52796F]">
                ₺{variant.price.toFixed(2)}
              </span>
            )}
          </div>
          <button
            onClick={() => onEditVariant(variant)}
            className="p-1.5 text-primary/60 hover:text-primary hover:bg-primary/10 rounded-md transition-colors opacity-0 group-hover:opacity-100"
            title="Düzenle"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
            </svg>
          </button>
        </div>
      ))}
    </div>
  );
};

// Product Details Component
const ProductDetails = ({ 
  productId,
  onEditVariant 
}: { 
  productId: string;
  onEditVariant: (variant: ProductVariant) => void;
}) => {
  const { data, isLoading, error } = useGetProductIngredientsAndNutritionQuery(productId);

  if (isLoading) return <div className="p-4 text-text/60">Yükleniyor...</div>;
  if (error) return <div className="p-4 text-red-500">Detaylar yüklenemedi.</div>;
  if (!data) return null;

  const { ingredients, nutritionFacts } = data;

  return (
    <tr>
      <td colSpan={6} className="bg-neutral/20 px-6 py-6">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Sol: İçindekiler */}
          <div className="bg-white rounded-lg p-4 border border-primary/10">
            <h4 className="text-md font-semibold mb-3 text-text flex items-center gap-2">
              <svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
              </svg>
              İçindekiler / Ingredients
            </h4>
            {(ingredients?.length ?? 0) > 0 ? (
              <ul className="space-y-2 max-h-64 overflow-y-auto">
                {ingredients.map((ing, idx) => (
                  <li key={idx} className="flex flex-col text-sm text-text/80">
                    <div className="flex items-start gap-2">
                      <span className="text-primary mt-1">•</span>
                      <span>
                        <span className="font-medium">{ing.name}</span>
                        {ing.eCode && <span className="text-text/60"> (E{ing.eCode})</span>}
                        {typeof ing.percentage === 'number' && (
                          <span className="text-primary font-semibold"> - %{ing.percentage}</span>
                        )}
                      </span>
                    </div>
                    {ing.subIngredients && ing.subIngredients.length > 0 && (
                      <ul className="pl-6 mt-1 space-y-1">
                        {ing.subIngredients.map((sub, subIdx) => (
                          <li key={subIdx} className="flex items-start gap-2 text-xs text-text/70">
                            <span className="text-primary/60">-</span>
                            <span>
                              {sub.name}
                              {sub.eCode && <span className="text-text/50"> (E{sub.eCode})</span>}
                              {typeof sub.percentage === 'number' && (
                                <span className="text-primary/80"> %{sub.percentage}</span>
                              )}
                            </span>
                          </li>
                        ))}
                      </ul>
                    )}
                  </li>
                ))}
              </ul>
            ) : (
              <div className="text-text/40 text-sm">Bilgi yok</div>
            )}
          </div>

          {/* Orta: Besin Değerleri */}
          <div className="bg-white rounded-lg p-4 border border-primary/10">
            <h4 className="text-md font-semibold mb-3 text-text flex items-center gap-2">
              <svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
              </svg>
              Besin Değerleri / Nutrition Facts
            </h4>
            {nutritionFacts ? (
              <div className="space-y-2 text-sm max-h-64 overflow-y-auto">
                <div className="flex justify-between py-1 border-b border-primary/10">
                  <span className="text-text/70">Servis Boyutu:</span>
                  <span className="font-medium text-text">{nutritionFacts.servingSize}</span>
                </div>
                <div className="flex justify-between py-1">
                  <span className="text-text/70">Kalori:</span>
                  <span className="font-medium text-text">{nutritionFacts.calories} kcal</span>
                </div>
                <div className="flex justify-between py-1">
                  <span className="text-text/70">Yağ:</span>
                  <span className="font-medium text-text">{nutritionFacts.fat} g</span>
                </div>
                <div className="flex justify-between py-1 pl-4">
                  <span className="text-text/60 text-xs">Doymuş Yağ:</span>
                  <span className="text-text/80 text-xs">{nutritionFacts.saturatedFat} g</span>
                </div>
                <div className="flex justify-between py-1 pl-4">
                  <span className="text-text/60 text-xs">Trans Yağ:</span>
                  <span className="text-text/80 text-xs">{nutritionFacts.transFat} g</span>
                </div>
                <div className="flex justify-between py-1">
                  <span className="text-text/70">Karbonhidrat:</span>
                  <span className="font-medium text-text">{nutritionFacts.carbohydrate} g</span>
                </div>
                <div className="flex justify-between py-1 pl-4">
                  <span className="text-text/60 text-xs">Şeker:</span>
                  <span className="text-text/80 text-xs">{nutritionFacts.sugars} g</span>
                </div>
                <div className="flex justify-between py-1">
                  <span className="text-text/70">Lif:</span>
                  <span className="font-medium text-text">{nutritionFacts.fibre} g</span>
                </div>
                <div className="flex justify-between py-1">
                  <span className="text-text/70">Protein:</span>
                  <span className="font-medium text-text">{nutritionFacts.protein} g</span>
                </div>
                {nutritionFacts.extraFields && Object.keys(nutritionFacts.extraFields).length > 0 && (
                  <div className="mt-3 pt-3 border-t border-primary/10">
                    <div className="font-semibold text-xs text-text/70 mb-2">Ekstra Besin Bilgileri:</div>
                    {Object.entries(nutritionFacts.extraFields).map(([key, value]) => (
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

          {/* Sağ: Varyantlar (Barkodlar) */}
          <div className="bg-white rounded-lg p-4 border border-primary/10">
            <h4 className="text-md font-semibold mb-3 text-text flex items-center gap-2">
              <svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v1m6 11h2m-6 0h-2v4m0-11v3m0 0h.01M12 12h4.01M16 20h4M4 12h4m12 0h.01M5 8h2a1 1 0 001-1V5a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1zm12 0h2a1 1 0 001-1V5a1 1 0 00-1-1h-2a1 1 0 00-1 1v2a1 1 0 001 1zM5 20h2a1 1 0 001-1v-2a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1z" />
              </svg>
              Varyantlar / Barkodlar
            </h4>
            <VariantsList productId={productId} onEditVariant={onEditVariant} />
          </div>
        </div>
      </td>
    </tr>
  );
};

const ProductsPage = () => {
  const [currentPage, setCurrentPage] = useState(1);
  const size = 10;
  const { data: products = [], isLoading } = useGetProductsQuery({ currentPage, size });
  const [createProduct] = useCreateProductMutation();
  const [createVariant] = useCreateProductVariantMutation();
  const [updateVariant] = useUpdateProductVariantMutation();
  
  const [expandedId, setExpandedId] = useState<string | null>(null);
  const [openModal, setOpenModal] = useState(false);
  
  // Variant modal states
  const [variantModalOpen, setVariantModalOpen] = useState(false);
  const [variantModalProductId, setVariantModalProductId] = useState<string | null>(null);
  const [variantModalProductName, setVariantModalProductName] = useState<string>("");
  const [editingVariant, setEditingVariant] = useState<ProductVariant | null>(null);

  const handleAddProduct = async (data: CreateProductRequest) => {
    const formData = new FormData();
    formData.append('ProductName', data.productName);
    formData.append('BrandId', data.brandId);
    formData.append('CategoryId', data.categoryId);
    formData.append('IsFinal', data.isFinal.toString());

    // Ingredients
    if (data.ingredients && data.ingredients.ingredients) {
        const appendIngredients = (ingredients: typeof data.ingredients.ingredients, prefix: string) => {
            ingredients.forEach((ing, index) => {
                const currentPrefix = `${prefix}[${index}]`;
                formData.append(`${currentPrefix}.Name`, ing.name);
                if (ing.percentage !== undefined) formData.append(`${currentPrefix}.Percentage`, ing.percentage.toString());
                if (ing.eCode) formData.append(`${currentPrefix}.ECode`, ing.eCode);
                
                if (ing.subIngredients && ing.subIngredients.length > 0) {
                    appendIngredients(ing.subIngredients, `${currentPrefix}.SubIngredients`);
                }
            });
        };
        appendIngredients(data.ingredients.ingredients, 'Ingredients.Ingredients');
    }

    // NutritionFacts
    if (data.nutritionFacts) {
        const nf = data.nutritionFacts;
        formData.append('NutritionFacts.ServingSize', nf.servingSize);
        formData.append('NutritionFacts.PerPortion', nf.perPortion.toString());
        formData.append('NutritionFacts.Calories', nf.calories.toString());
        formData.append('NutritionFacts.Fat', nf.fat.toString());
        formData.append('NutritionFacts.SaturatedFat', nf.saturatedFat.toString());
        formData.append('NutritionFacts.TransFat', nf.transFat.toString());
        formData.append('NutritionFacts.Carbohydrate', nf.carbohydrate.toString());
        formData.append('NutritionFacts.Sugars', nf.sugars.toString());
        formData.append('NutritionFacts.Fibre', nf.fibre.toString());
        formData.append('NutritionFacts.Protein', nf.protein.toString());
        
        if (nf.extraFields) {
            Object.entries(nf.extraFields).forEach(([key, value], index) => {
                 formData.append(`NutritionFacts.ExtraFields[${index}].Key`, key);
                 formData.append(`NutritionFacts.ExtraFields[${index}].Value`, String(value));
            });
        }
    }

    // Images
    if (data.images) {
        data.images.forEach((file) => {
            formData.append('Images', file);
        });
    }

    try {
      await createProduct(formData).unwrap();
      setOpenModal(false);
    } catch (err) {
      console.error("Failed to create product", err);
      alert("Ürün eklenirken bir hata oluştu.");
    }
  };

  const handleOpenVariantModal = (productId: string, productName: string, variant?: ProductVariant) => {
    setVariantModalProductId(productId);
    setVariantModalProductName(productName);
    setEditingVariant(variant || null);
    setVariantModalOpen(true);
  };

  const handleCloseVariantModal = () => {
    setVariantModalOpen(false);
    setVariantModalProductId(null);
    setVariantModalProductName("");
    setEditingVariant(null);
  };

  const handleVariantSubmit = async (data: { barcode: string; weights: string; price?: number }) => {
    if (!variantModalProductId) return;

    try {
      if (editingVariant?.id) {
        // Update existing variant
        await updateVariant({
          id: editingVariant.id,
          barcode: data.barcode,
          weights: data.weights,
          price: data.price,
        }).unwrap();
      } else {
        // Create new variant
        await createVariant({
          productId: variantModalProductId,
          barcode: data.barcode,
          weights: data.weights,
          price: data.price,
        }).unwrap();
      }
      handleCloseVariantModal();
    } catch (err) {
      console.error("Failed to save variant", err);
      alert("Varyant kaydedilirken bir hata oluştu.");
    }
  };

  const handleEditVariant = (variant: ProductVariant) => {
    const product = products.find(p => p.id === variant.productId);
    handleOpenVariantModal(variant.productId, product?.productName || "", variant);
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
            <p className="text-sm text-text/60 mt-1">Toplam {products.length} ürün</p>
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
                  Ürün Adı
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
                  Varyantlar
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  İşlemler
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-primary/10">
              {products.map((product) => (
                <React.Fragment key={product.id}>
                  <tr className="hover:bg-neutral/30 transition-colors">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-text">{product.productName}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                      {product.brandId}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                      {product.categoryId}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`px-3 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-[#52796F]/20 text-[#52796F]`}
                      >
                        {'Aktif'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <button
                        onClick={() => handleOpenVariantModal(product.id, product.productName)}
                        className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-primary bg-primary/10 hover:bg-primary/20 rounded-md transition-colors"
                        title="Barkod Ekle"
                      >
                        <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                        </svg>
                        Barkod Ekle
                      </button>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm">
                      <div className="flex items-center gap-2">
                        <button
                          onClick={() => setExpandedId(expandedId === product.id ? null : product.id)}
                          className="p-2 text-primary hover:bg-primary/10 rounded-md transition-colors"
                          title="Detayları Göster"
                        >
                          <svg className={`w-4 h-4 transition-transform ${expandedId === product.id ? 'rotate-180' : ''}`} fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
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
                    <ProductDetails productId={product.id} onEditVariant={handleEditVariant} />
                  )}
                </React.Fragment>
              ))}
            </tbody>
          </table>
        </div>
        
        {/* Pagination Controls */}
        <div className="px-6 py-4 border-t border-primary/10 flex items-center justify-between bg-neutral/5">
          <div className="text-sm text-text/60">
            Sayfa {currentPage}
          </div>
          <div className="flex gap-2">
            <button
              onClick={() => setCurrentPage(p => Math.max(1, p - 1))}
              disabled={currentPage === 1}
              className="px-3 py-1 text-sm border border-primary/20 rounded hover:bg-white disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              Önceki
            </button>
            <button
              onClick={() => setCurrentPage(p => p + 1)}
              disabled={products.length < size}
              className="px-3 py-1 text-sm border border-primary/20 rounded hover:bg-white disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              Sonraki
            </button>
          </div>
        </div>
      </div>

      <ProductModal
        open={openModal}
        onClose={() => setOpenModal(false)}
        onSubmit={handleAddProduct}
      />

      <VariantModal
        open={variantModalOpen}
        onClose={handleCloseVariantModal}
        onSubmit={handleVariantSubmit}
        editingVariant={editingVariant}
        productName={variantModalProductName}
      />
    </div>
  );
};

export default ProductsPage;
