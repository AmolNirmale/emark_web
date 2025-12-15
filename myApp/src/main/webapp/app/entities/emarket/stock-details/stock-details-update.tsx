import React, { useEffect } from 'react';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getProductDetails } from 'app/entities/emarket/product-details/product-details.reducer';

import { createEntity, getEntity, reset, updateEntity } from './stock-details.reducer';

export const StockDetailsUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const productDetails = useAppSelector(state => state.myapp.productDetails.entities);
  const stockDetailsEntity = useAppSelector(state => state.myapp.stockDetails.entity);
  const loading = useAppSelector(state => state.myapp.stockDetails.loading);
  const updating = useAppSelector(state => state.myapp.stockDetails.updating);
  const updateSuccess = useAppSelector(state => state.myapp.stockDetails.updateSuccess);

  const handleClose = () => {
    navigate('/stock-details');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getProductDetails({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...stockDetailsEntity,
      ...values,
      productDetails: productDetails.find(it => it.id.toString() === values.productDetails?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...stockDetailsEntity,
          productDetails: stockDetailsEntity?.productDetails?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="myApp.emarketStockDetails.home.createOrEditLabel" data-cy="StockDetailsCreateUpdateHeading">
            <Translate contentKey="myApp.emarketStockDetails.home.createOrEditLabel">Create or edit a StockDetails</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="stock-details-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('myApp.emarketStockDetails.stockId')}
                id="stock-details-stockId"
                name="stockId"
                data-cy="stockId"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('myApp.emarketStockDetails.stockAvailable')}
                id="stock-details-stockAvailable"
                name="stockAvailable"
                data-cy="stockAvailable"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('myApp.emarketStockDetails.quanity')}
                id="stock-details-quanity"
                name="quanity"
                data-cy="quanity"
                type="text"
              />
              <ValidatedField
                label={translate('myApp.emarketStockDetails.color')}
                id="stock-details-color"
                name="color"
                data-cy="color"
                type="text"
              />
              <ValidatedField
                label={translate('myApp.emarketStockDetails.cashonly')}
                id="stock-details-cashonly"
                name="cashonly"
                data-cy="cashonly"
                type="text"
              />
              <ValidatedField
                id="stock-details-productDetails"
                name="productDetails"
                data-cy="productDetails"
                label={translate('myApp.emarketStockDetails.productDetails')}
                type="select"
              >
                <option value="" key="0" />
                {productDetails
                  ? productDetails.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/stock-details" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default StockDetailsUpdate;
