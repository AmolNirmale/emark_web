import React, { useEffect } from 'react';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { createEntity, getEntity, reset, updateEntity } from './product-details.reducer';

export const ProductDetailsUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const productDetailsEntity = useAppSelector(state => state.myapp.productDetails.entity);
  const loading = useAppSelector(state => state.myapp.productDetails.loading);
  const updating = useAppSelector(state => state.myapp.productDetails.updating);
  const updateSuccess = useAppSelector(state => state.myapp.productDetails.updateSuccess);

  const handleClose = () => {
    navigate('/product-details');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.productPrice !== undefined && typeof values.productPrice !== 'number') {
      values.productPrice = Number(values.productPrice);
    }

    const entity = {
      ...productDetailsEntity,
      ...values,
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
          ...productDetailsEntity,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="myApp.emarketProductDetails.home.createOrEditLabel" data-cy="ProductDetailsCreateUpdateHeading">
            <Translate contentKey="myApp.emarketProductDetails.home.createOrEditLabel">Create or edit a ProductDetails</Translate>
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
                  id="product-details-id"
                  label={translate('myApp.emarketProductDetails.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('myApp.emarketProductDetails.productDescription')}
                id="product-details-productDescription"
                name="productDescription"
                data-cy="productDescription"
                type="text"
              />
              <ValidatedField
                label={translate('myApp.emarketProductDetails.productName')}
                id="product-details-productName"
                name="productName"
                data-cy="productName"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('myApp.emarketProductDetails.productCategory')}
                id="product-details-productCategory"
                name="productCategory"
                data-cy="productCategory"
                type="text"
              />
              <ValidatedField
                label={translate('myApp.emarketProductDetails.pictureAvailable')}
                id="product-details-pictureAvailable"
                name="pictureAvailable"
                data-cy="pictureAvailable"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('myApp.emarketProductDetails.productPrice')}
                id="product-details-productPrice"
                name="productPrice"
                data-cy="productPrice"
                type="text"
              />
              <ValidatedField
                label={translate('myApp.emarketProductDetails.productImage')}
                id="product-details-productImage"
                name="productImage"
                data-cy="productImage"
                type="text"
              />
              <ValidatedField
                label={translate('myApp.emarketProductDetails.stockId')}
                id="product-details-stockId"
                name="stockId"
                data-cy="stockId"
                type="text"
              />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/product-details" replace color="info">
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

export default ProductDetailsUpdate;
