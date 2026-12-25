// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2017.
//
package org.phoenixctms.ctsms.domain.test;

import org.phoenixctms.ctsms.domain.DaoTransformTestBase;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * @see org.phoenixctms.ctsms.domain.BundleText
*/
@Test(groups={"transform","BundleTextDao"})
public class BundleTextDaoTransformTest extends DaoTransformTestBase {

  /**
   * Test for method BundleTextDao.toBundleTextInVO
   *
   * @see org.phoenixctms.ctsms.domain.BundleTextDao#toBundleTextInVO(org.phoenixctms.ctsms.domain.BundleText source, org.phoenixctms.ctsms.vo.BundleTextInVO target)
   */
  @Test
  public void testToBundleTextInVO() {
    Assert.fail("Test 'BundleTextDaoTransformTest.testToBundleTextInVO' not implemented!");
  }

    /**
   * Test for method bundleTextInVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.BundleTextDao#bundleTextInVOToEntity(org.phoenixctms.ctsms.vo.BundleTextInVO source, org.phoenixctms.ctsms.domain.BundleText target, boolean copyIfNull)
   */
  @Test
  public void testBundleTextInVOToEntity() {
    Assert.fail("Test 'BundleTextDaoTransformTest.testBundleTextInVOToEntity' not implemented!");
  }

  /**
   * Test for method BundleTextDao.toBundleTextOutVO
   *
   * @see org.phoenixctms.ctsms.domain.BundleTextDao#toBundleTextOutVO(org.phoenixctms.ctsms.domain.BundleText source, org.phoenixctms.ctsms.vo.BundleTextOutVO target)
   */
  @Test
  public void testToBundleTextOutVO() {
    Assert.fail("Test 'BundleTextDaoTransformTest.testToBundleTextOutVO' not implemented!");
  }

    /**
   * Test for method bundleTextOutVOToEntity
   *
   * @see org.phoenixctms.ctsms.domain.BundleTextDao#bundleTextOutVOToEntity(org.phoenixctms.ctsms.vo.BundleTextOutVO source, org.phoenixctms.ctsms.domain.BundleText target, boolean copyIfNull)
   */
  @Test
  public void testBundleTextOutVOToEntity() {
    Assert.fail("Test 'BundleTextDaoTransformTest.testBundleTextOutVOToEntity' not implemented!");
  }

}