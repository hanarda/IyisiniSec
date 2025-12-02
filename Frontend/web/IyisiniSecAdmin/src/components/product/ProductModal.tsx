import React, { useState } from "react";
import type { CreateProductRequest, CreateProductNutritionFactsDto, IngredientDto } from "../../app/productApi";
import { useGetBrandsQuery } from "../../app/brandApi";
import { useGetCategoriesQuery, useGetChildCategoriesQuery } from "../../app/categoryApi";

type Props = {
  open: boolean;
  onClose: () => void;
  onSubmit: (data: CreateProductRequest) => void;
  // brandOptions and categoryOptions are removed from props as they are handled internally
};

const emptyNutrition: CreateProductNutritionFactsDto = {
  servingSize: "",
  perPortion: false,
  calories: 0,
  fat: 0,
  saturatedFat: 0,
  transFat: 0,
  carbohydrate: 0,
  sugars: 0,
  fibre: 0,
  protein: 0,
  extraFields: {}
};

// Recursive Ingredient List Component
const IngredientList: React.FC<{
  ingredients: IngredientDto[];
  path?: number[];
  onAddSub: (path: number[]) => void;
  onRemove: (path: number[]) => void;
}> = ({ ingredients, path = [], onAddSub, onRemove }) => {
  return (
    <ul className="pl-4 space-y-1">
      {ingredients.map((ing, idx) => {
        const currentPath = [...path, idx];
        return (
          <li key={idx} className="text-sm">
            <div className="flex items-center gap-2 group">
              <span className="font-medium">{ing.name}</span>
              {ing.percentage && <span className="text-gray-500">%{ing.percentage}</span>}
              {ing.eCode && <span className="text-gray-500 text-xs bg-gray-100 px-1 rounded">{ing.eCode}</span>}
              
              <div className="opacity-0 group-hover:opacity-100 transition-opacity flex gap-1">
                  <button type="button" onClick={() => onAddSub(currentPath)} className="text-xs text-blue-600 hover:underline px-1" title="Alt bileşen ekle">+ Alt</button>
                  <button type="button" onClick={() => onRemove(currentPath)} className="text-xs text-red-600 hover:underline px-1" title="Sil">Sil</button>
              </div>
            </div>
            {ing.subIngredients && ing.subIngredients.length > 0 && (
              <IngredientList 
                ingredients={ing.subIngredients} 
                path={currentPath} 
                onAddSub={onAddSub} 
                onRemove={onRemove} 
              />
            )}
          </li>
        );
      })}
    </ul>
  );
};

const ProductModal: React.FC<Props> = ({ open, onClose, onSubmit }) => {
  const [form, setForm] = useState<CreateProductRequest>({
    barcode: "",
    productName: "",
    price: undefined,
    brandId: "",
    categoryId: "",
    isFinal: true,
    ingredients: { ingredients: [] },
    nutritionFacts: emptyNutrition,
    images: []
  });

  const [ingredientInput, setIngredientInput] = useState<IngredientDto>({ name: "" });
  const [extraFieldInput, setExtraFieldInput] = useState<{ key: string; value: string }>({ key: "", value: "" });

  // --- Brand Search Logic ---
  const [brandSearch, setBrandSearch] = useState("");
  const [showBrandDropdown, setShowBrandDropdown] = useState(false);
  const { data: brands = [] } = useGetBrandsQuery({ currentPage: 1, size: 20, search: brandSearch }, { skip: !open });
  const [selectedBrandName, setSelectedBrandName] = useState("");

  // --- Category Drill-down Logic ---
  const [categoryPath, setCategoryPath] = useState<{ id: string; name: string }[]>([]);
  const [currentParentId, setCurrentParentId] = useState<string | null>(null);
  
  // Fetch roots if no parent, otherwise fetch children
  const { data: rootCategories = [] } = useGetCategoriesQuery(undefined, { skip: !open || currentParentId !== null });
  const { data: childCategories = [], isFetching: isFetchingChildren } = useGetChildCategoriesQuery(currentParentId!, { skip: !open || currentParentId === null });

  const currentOptions = currentParentId === null 
    ? rootCategories.map(c => ({ id: String(c.id), name: c.categoryName })) 
    : childCategories.map(c => ({ id: String(c.id), name: c.categoryName }));

  const handleCategorySelect = (id: string, name: string) => {
    // Add to path
    setCategoryPath(prev => [...prev, { id, name }]);
    // Set as current parent to fetch its children
    setCurrentParentId(id);
    // Update form (temporarily, will be final if no children found)
    setForm(f => ({ ...f, categoryId: id }));
  };

  const handleCategoryBack = () => {
    if (categoryPath.length === 0) return;
    const newPath = categoryPath.slice(0, -1);
    setCategoryPath(newPath);
    if (newPath.length === 0) {
      setCurrentParentId(null);
      setForm(f => ({ ...f, categoryId: "" }));
    } else {
      const last = newPath[newPath.length - 1];
      setCurrentParentId(last.id);
      setForm(f => ({ ...f, categoryId: last.id }));
    }
  };
  
  const resetCategory = () => {
      setCategoryPath([]);
      setCurrentParentId(null);
      setForm(f => ({ ...f, categoryId: "" }));
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files) {
      setForm(f => ({ ...f, images: Array.from(e.target.files || []) }));
    }
  };

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex justify-center items-center bg-black/40 transition-opacity duration-200 animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg p-6 w-full max-w-2xl shadow animate-modal-in relative max-h-[90vh] overflow-y-auto"
        onClick={e => e.stopPropagation()}
      >
        <h3 className="text-lg font-semibold mb-4">Yeni Ürün Ekle</h3>
        <form onSubmit={e => { e.preventDefault(); onSubmit(form); }} className="space-y-3">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block">Barcode
                <input type="text" value={form.barcode} onChange={e => setForm(f => ({ ...f, barcode: e.target.value }))} className="mt-1 block w-full p-2 border rounded" required />
              </label>
            </div>
            <div>
              <label className="block">Ürün Adı
                <input type="text" value={form.productName} onChange={e => setForm(f => ({ ...f, productName: e.target.value }))} className="mt-1 block w-full p-2 border rounded" required />
              </label>
            </div>
            <div>
              <label className="block">Fiyat
                <input type="number" value={form.price === undefined ? "" : form.price} min={0} step={0.01} onChange={e => setForm(f => ({ ...f, price: +e.target.value }))} className="mt-1 block w-full p-2 border rounded" />
              </label>
            </div>
            
            {/* Brand Autocomplete */}
            <div className="relative">
              <label className="block">Marka</label>
              <input 
                type="text" 
                value={selectedBrandName || brandSearch}
                onChange={e => {
                    setBrandSearch(e.target.value);
                    setSelectedBrandName(""); // Clear selection if typing
                    setForm(f => ({ ...f, brandId: "" }));
                    setShowBrandDropdown(true);
                }}
                onFocus={() => setShowBrandDropdown(true)}
                className="mt-1 block w-full p-2 border rounded" 
                placeholder="Marka ara..."
                required={!form.brandId}
              />
              {showBrandDropdown && brandSearch && (
                  <div className="absolute z-10 w-full bg-white border rounded shadow-lg max-h-40 overflow-y-auto mt-1">
                      {brands.length > 0 ? (
                          brands.map(b => (
                              <div 
                                key={b.id} 
                                className="p-2 hover:bg-gray-100 cursor-pointer"
                                onClick={() => {
                                    setForm(f => ({ ...f, brandId: String(b.id) }));
                                    setSelectedBrandName(b.brandName);
                                    setBrandSearch("");
                                    setShowBrandDropdown(false);
                                }}
                              >
                                  {b.brandName}
                              </div>
                          ))
                      ) : (
                          <div className="p-2 text-gray-500">Sonuç bulunamadı</div>
                      )}
                  </div>
              )}
              {/* Overlay to close dropdown */}
              {showBrandDropdown && (
                  <div className="fixed inset-0 z-0" onClick={() => setShowBrandDropdown(false)} />
              )}
            </div>

            {/* Category Drill-down */}
            <div className="col-span-2">
              <label className="block mb-1">Kategori</label>
              <div className="p-3 border rounded bg-gray-50">
                  {/* Breadcrumbs */}
                  <div className="flex items-center gap-2 mb-2 text-sm">
                      <button type="button" onClick={resetCategory} className={`hover:underline ${categoryPath.length === 0 ? 'font-bold' : 'text-blue-600'}`}>Ana Kategori</button>
                      {categoryPath.map((cat, idx) => (
                          <React.Fragment key={cat.id}>
                              <span>&gt;</span>
                              <span className={idx === categoryPath.length - 1 ? 'font-bold' : ''}>{cat.name}</span>
                          </React.Fragment>
                      ))}
                  </div>
                  
                  {/* Selection Area */}
                  {isFetchingChildren ? (
                      <div className="text-sm text-gray-500">Yükleniyor...</div>
                  ) : (
                      <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                          {currentOptions.length > 0 ? (
                              currentOptions.map(opt => (
                                  <button
                                    key={opt.id}
                                    type="button"
                                    onClick={() => handleCategorySelect(opt.id, opt.name)}
                                    className="px-3 py-2 bg-white border rounded hover:bg-teal-50 text-left text-sm truncate"
                                    title={opt.name}
                                  >
                                      {opt.name}
                                  </button>
                              ))
                          ) : (
                              <div className="col-span-3 text-sm text-green-600 font-medium flex items-center gap-2">
                                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" /></svg>
                                  Son kategori seçildi.
                              </div>
                          )}
                      </div>
                  )}
                  {categoryPath.length > 0 && currentOptions.length > 0 && (
                      <button type="button" onClick={handleCategoryBack} className="mt-2 text-xs text-gray-500 hover:text-gray-700 underline">
                          &lt; Geri
                      </button>
                  )}
                  <input type="hidden" required value={form.categoryId} />
              </div>
            </div>

            <div className="flex items-center h-full">
              <label className="flex items-center gap-2 cursor-pointer">
                <input type="checkbox" className="form-checkbox" checked={form.isFinal} onChange={e => setForm(f => ({ ...f, isFinal: e.target.checked }))} /> Tamamlandı
              </label>
            </div>
          </div>

          {/* Images */}
          <div>
            <label className="block font-medium mb-1">Ürün Görselleri</label>
            <input type="file" multiple accept="image/*" onChange={handleFileChange} className="block w-full text-sm text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-violet-50 file:text-violet-700 hover:file:bg-violet-100"/>
            <div className="mt-2 flex gap-2 overflow-x-auto">
                {form.images && form.images.map((file, i) => (
                    <span key={i} className="text-xs bg-gray-100 px-2 py-1 rounded">{file.name}</span>
                ))}
            </div>
          </div>

          {/* Ingredients list & ekle*/}
          <div>
            <label className="block font-medium mb-1">İçindekiler</label>
            
            {/* Input Area */}
            <div className="flex gap-2 mb-3 p-3 bg-gray-50 rounded border">
              <div className="flex-1 grid grid-cols-1 sm:grid-cols-3 gap-2">
                  <input type="text" placeholder="Adı" value={ingredientInput.name}
                    onChange={e => setIngredientInput(v => ({ ...v, name: e.target.value }))} className="p-2 border rounded w-full" />
                  <input type="number" placeholder="%" value={ingredientInput.percentage ?? ''} min={0} max={100}
                    onChange={e => setIngredientInput(v => ({ ...v, percentage: +e.target.value }))} className="p-2 border rounded w-full" />
                  <input type="text" placeholder="E Kodu" value={ingredientInput.eCode ?? ''}
                    onChange={e => setIngredientInput(v => ({ ...v, eCode: e.target.value }))} className="p-2 border rounded w-full" />
              </div>
              <button type="button" className="bg-teal-600 text-white px-4 py-2 rounded self-start" onClick={() => {
                if (ingredientInput.name) {
                  // Add to root
                  setForm(f => ({ ...f, ingredients: { ...f.ingredients, ingredients: [...f.ingredients.ingredients, { ...ingredientInput }] } }));
                  setIngredientInput({ name: "" });
                }
              }}>Ekle</button>
            </div>

            {/* Recursive List */}
            <div className="border rounded p-2 max-h-60 overflow-y-auto">
                <IngredientList 
                    ingredients={form.ingredients.ingredients} 
                    onAddSub={(path) => {
                        // Prompt for sub-ingredient (simple implementation for now)
                        const name = prompt("Alt bileşen adı:");
                        if (!name) return;
                        const percentageStr = prompt("Yüzde (opsiyonel):");
                        const percentage = percentageStr ? parseFloat(percentageStr) : undefined;
                        const eCode = prompt("E Kodu (opsiyonel):") || undefined;

                        const newIng: IngredientDto = { name, percentage, eCode };

                        setForm(prev => {
                            const newIngredients = [...prev.ingredients.ingredients];
                            
                            // Helper to find and update
                            const addRecursive = (list: IngredientDto[], currentPath: number[]): boolean => {
                                const idx = currentPath[0];
                                if (currentPath.length === 1) {
                                    if (!list[idx].subIngredients) list[idx].subIngredients = [];
                                    list[idx].subIngredients!.push(newIng);
                                    return true;
                                }
                                if (list[idx].subIngredients) {
                                    return addRecursive(list[idx].subIngredients!, currentPath.slice(1));
                                }
                                return false;
                            };
                            
                            addRecursive(newIngredients, path);
                            return { ...prev, ingredients: { ...prev.ingredients, ingredients: newIngredients } };
                        });
                    }}
                    onRemove={(path) => {
                        if(!confirm("Silmek istediğinize emin misiniz?")) return;
                        setForm(prev => {
                            const newIngredients = [...prev.ingredients.ingredients];
                             const removeRecursive = (list: IngredientDto[], currentPath: number[]) => {
                                const idx = currentPath[0];
                                if (currentPath.length === 1) {
                                    list.splice(idx, 1);
                                    return;
                                }
                                if (list[idx].subIngredients) {
                                    removeRecursive(list[idx].subIngredients!, currentPath.slice(1));
                                }
                            };
                            removeRecursive(newIngredients, path);
                            return { ...prev, ingredients: { ...prev.ingredients, ingredients: newIngredients } };
                        });
                    }}
                />
                {form.ingredients.ingredients.length === 0 && <div className="text-gray-400 text-center py-2">Henüz içerik eklenmedi.</div>}
            </div>
          </div>
          {/* Nutrition Facts inputlar */}
          <div>
            <label className="block font-medium">Besin Değerleri</label>
            <div className="grid grid-cols-2 gap-2 mb-2">
              <input className="p-2 border rounded" type="text" placeholder="Servis Boyutu" value={form.nutritionFacts.servingSize} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, servingSize: e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Kalori" value={form.nutritionFacts.calories || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, calories: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Yağ" value={form.nutritionFacts.fat || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, fat: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Doymuş Yağ" value={form.nutritionFacts.saturatedFat || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, saturatedFat: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Trans Yağ" value={form.nutritionFacts.transFat || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, transFat: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Karbonhidrat" value={form.nutritionFacts.carbohydrate || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, carbohydrate: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Şeker" value={form.nutritionFacts.sugars || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, sugars: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Lif" value={form.nutritionFacts.fibre || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, fibre: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Protein" value={form.nutritionFacts.protein || ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts, protein: +e.target.value } }))} />
            </div>
            {/* Ekstra besin alanları */}
            <div className="flex gap-2 mb-2">
              <input className="p-2 border rounded" type="text" placeholder="Ekstra alan adı"
                value={extraFieldInput.key}
                onChange={e => setExtraFieldInput(v => ({ ...v, key: e.target.value }))}
               />
              <input className="p-2 border rounded" type="text" placeholder="Değer"
                value={extraFieldInput.value}
                onChange={e => setExtraFieldInput(v => ({ ...v, value: e.target.value }))}
               />
              <button type="button" className="bg-teal-600 text-white px-3 py-2 rounded" onClick={() => {
                if (extraFieldInput.key) {
                  setForm(f => ({
                    ...f,
                    nutritionFacts: {
                      ...f.nutritionFacts,
                      extraFields: {
                        ...f.nutritionFacts.extraFields,
                        [extraFieldInput.key]: extraFieldInput.value
                      }
                    },
                  }));
                  setExtraFieldInput({ key: "", value: "" });
                }
              }}>Ekle</button>
            </div>
            <div className="flex flex-wrap gap-2">
              {Object.entries(form.nutritionFacts.extraFields).map(([k, v]) => (
                <span key={k} className="px-2 py-1 bg-gray-100 rounded text-sm">{k}: {v}</span>
              ))}
            </div>
          </div>
          <div className="flex justify-end gap-2">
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

export default ProductModal;
