import React, { useState } from "react";
import type { Ingredient, NutritionFacts, CreateProductRequest } from "../../app/productApi";

type Props = {
  open: boolean;
  onClose: () => void;
  onSubmit: (data: CreateProductRequest) => void;
  brandOptions: { id: string, name: string }[];
  categoryOptions: { id: string, name: string }[];
};

const emptyNutrition: NutritionFacts = {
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

const ProductModal: React.FC<Props> = ({ open, onClose, onSubmit, brandOptions, categoryOptions }) => {
  const [form, setForm] = useState<CreateProductRequest>({
    barcode: "",
    productName: "",
    price: undefined,
    brandId: "",
    categoryId: "",
    isFinal: false,
    ingredients: [],
    nutritionFacts: emptyNutrition
  });

  const [ingredientInput, setIngredientInput] = useState<{ name: string; percentage?: number; eCode?: string }>({ name: "" });
  const [extraFieldInput, setExtraFieldInput] = useState<{ key: string; value: string }>({ key: "", value: "" });

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex justify-center items-center bg-black/40 transition-opacity duration-200 animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg p-6 w-full max-w-2xl shadow animate-modal-in relative"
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
            <div>
              <label className="block">Marka
                <select value={form.brandId} onChange={e => setForm(f => ({ ...f, brandId: e.target.value }))} className="mt-1 block w-full p-2 border rounded" required>
                  <option value="">Seçiniz</option>
                  {brandOptions.map(opt => <option key={opt.id} value={opt.id}>{opt.name}</option>)}
                </select>
              </label>
            </div>
            <div>
              <label className="block">Kategori
                <select value={form.categoryId} onChange={e => setForm(f => ({ ...f, categoryId: e.target.value }))} className="mt-1 block w-full p-2 border rounded" required>
                  <option value="">Seçiniz</option>
                  {categoryOptions.map(opt => <option key={opt.id} value={opt.id}>{opt.name}</option>)}
                </select>
              </label>
            </div>
            <div className="flex items-center h-full">
              <label className="flex items-center gap-2 cursor-pointer">
                <input type="checkbox" className="form-checkbox" checked={form.isFinal} onChange={e => setForm(f => ({ ...f, isFinal: e.target.checked }))} /> Tamamlandı
              </label>
            </div>
          </div>
          {/* Ingredients list & ekle*/}
          <div>
            <label className="block font-medium mb-1">İçindekiler</label>
            <div className="flex gap-2 mb-1">
              <input type="text" placeholder="Adı" value={ingredientInput.name}
                onChange={e => setIngredientInput(v => ({ ...v, name: e.target.value }))} className="p-2 border rounded w-32" />
              <input type="number" placeholder="%" value={ingredientInput.percentage ?? ''} min={0} max={100}
                onChange={e => setIngredientInput(v => ({ ...v, percentage: +e.target.value }))} className="p-2 border rounded w-20" />
              <input type="text" placeholder="E Kodu" value={ingredientInput.eCode ?? ''}
                onChange={e => setIngredientInput(v => ({ ...v, eCode: e.target.value }))} className="p-2 border rounded w-20" />
              <button type="button" className="bg-teal-600 text-white px-3 py-2 rounded" onClick={() => {
                if (ingredientInput.name) {
                  setForm(f => ({ ...f, ingredients: [...(f.ingredients || []), { ...ingredientInput }] }));
                  setIngredientInput({ name: "" });
                }
              }}>Ekle</button>
            </div>
            <div className="flex gap-2 flex-wrap">
              {form.ingredients && form.ingredients.length > 0 && form.ingredients.map((ing, i) => (
                <span key={i} className="px-2 py-1 bg-gray-100 rounded text-sm">{ing.name}{ing.eCode && ` (E${ing.eCode})`}{typeof ing.percentage === 'number' && ` %${ing.percentage}`}</span>
              ))}
            </div>
          </div>
          {/* Nutrition Facts inputlar */}
          <div>
            <label className="block font-medium">Besin Değerleri</label>
            <div className="grid grid-cols-2 gap-2 mb-2">
              <input className="p-2 border rounded" type="text" placeholder="Servis Boyutu" value={form.nutritionFacts?.servingSize ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, servingSize: e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Kalori" value={form.nutritionFacts?.calories ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, calories: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Yağ" value={form.nutritionFacts?.fat ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, fat: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Doymuş Yağ" value={form.nutritionFacts?.saturatedFat ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, saturatedFat: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Trans Yağ" value={form.nutritionFacts?.transFat ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, transFat: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Karbonhidrat" value={form.nutritionFacts?.carbohydrate ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, carbohydrate: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Şeker" value={form.nutritionFacts?.sugars ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, sugars: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Lif" value={form.nutritionFacts?.fibre ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, fibre: +e.target.value } }))} />
              <input className="p-2 border rounded" type="number" placeholder="Protein" value={form.nutritionFacts?.protein ?? ''} onChange={e => setForm(f => ({ ...f, nutritionFacts: { ...f.nutritionFacts!, protein: +e.target.value } }))} />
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
                      ...f.nutritionFacts!,
                      extraFields: {
                        ...f.nutritionFacts?.extraFields,
                        [extraFieldInput.key]: extraFieldInput.value
                      }
                    },
                  }));
                  setExtraFieldInput({ key: "", value: "" });
                }
              }}>Ekle</button>
            </div>
            <div className="flex flex-wrap gap-2">
              {form.nutritionFacts && form.nutritionFacts.extraFields && Object.entries(form.nutritionFacts.extraFields).map(([k, v]) => (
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
