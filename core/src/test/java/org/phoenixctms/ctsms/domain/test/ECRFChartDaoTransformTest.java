// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
//
package org.phoenixctms.ctsms.domain.test;

import org.phoenixctms.ctsms.domain.DaoTransformTestBase;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * @see org.phoenixctms.ctsms.domain.ECRFChart
*/
@Test(groups={"transform","ECRFChartDao"})
public class ECRFChartDaoTransformTest extends DaoTransformTestBase {

  /**
   * Test for method ECRFChartDao.toECRFChartInVO
   *
   * @see org.phoenixctms.ctsms.domain.ECRFChartDao#toECRFChartInVO(org.phoenixctms.ctsms.domain.ECRFChart source, org.phoenixctms.ctsms.vo.ECRFChartInVO target)
   */
  @Test
  public void testToECRFChartInVO() {
    Assert.fail("Test 'ECRFChartDaoTransformTest.testToECRFChartInVO' not implemented!");
  }

    /**
   * Test for method eCRFChartInVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.ECRFChartDao#eCRFChartInVOToEntity(org.phoenixctms.ctsms.vo.ECRFChartInVO source, org.phoenixctms.ctsms.domain.ECRFChart target, boolean copyIfNull)
   */
  @Test
  public void testECRFChartInVOToEntity() {
    Assert.fail("Test 'ECRFChartDaoTransformTest.testECRFChartInVOToEntity' not implemented!");
  }

  /**
   * Test for method ECRFChartDao.toECRFChartOutVO
   *
   * @see org.phoenixctms.ctsms.domain.ECRFChartDao#toECRFChartOutVO(org.phoenixctms.ctsms.domain.ECRFChart source, org.phoenixctms.ctsms.vo.ECRFChartOutVO target)
   */
  @Test
  public void testToECRFChartOutVO() {
    Assert.fail("Test 'ECRFChartDaoTransformTest.testToECRFChartOutVO' not implemented!");
  }

    /**
   * Test for method eCRFChartOutVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.ECRFChartDao#eCRFChartOutVOToEntity(org.phoenixctms.ctsms.vo.ECRFChartOutVO source, org.phoenixctms.ctsms.domain.ECRFChart target, boolean copyIfNull)
   */
  @Test
  public void testECRFChartOutVOToEntity() {
    Assert.fail("Test 'ECRFChartDaoTransformTest.testECRFChartOutVOToEntity' not implemented!");
  }

}