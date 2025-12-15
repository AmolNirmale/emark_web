import { IProductDetails } from 'app/shared/model/emarket/product-details.model';

export interface IStockDetails {
  id?: number;
  stockId?: string;
  stockAvailable?: boolean | null;
  quanity?: string | null;
  color?: string | null;
  cashonly?: string | null;
  productDetails?: IProductDetails | null;
}

export const defaultValue: Readonly<IStockDetails> = {
  stockAvailable: false,
};
