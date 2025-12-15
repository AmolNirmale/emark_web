export interface IProductDetails {
  id?: string;
  productDescription?: string | null;
  productName?: string;
  productCategory?: string | null;
  pictureAvailable?: boolean | null;
  productPrice?: number | null;
  productImage?: string | null;
  stockId?: string | null;
}

export const defaultValue: Readonly<IProductDetails> = {
  pictureAvailable: false,
};
