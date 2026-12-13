/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.nova.requests

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder

object AddressLookupRequests extends BaseRequest {

  private val beginAddressLookup  = addressLookupPath("begin")
  private val findYourAddress     = addressLookupPath("lookup")
  private val countryPicker       = addressLookupPath("country-picker")

  def navigateToBeginAddressLookup(isUK: Boolean): HttpRequestBuilder = {

    val expectedNextPage = if (isUK) findYourAddress else countryPicker

    http(s"Begin ${if (isUK) "UK" else "Non-UK"} Address Lookup")
      .get(s"$addressLookupBaseUrl$beginAddressLookup")
      .disableFollowRedirect
      .check(status.is(303))
      .check(saveCsrfToken())
      .check(header("Location").is(expectedNextPage))
  }

  val navigateToFindYourAddress: HttpRequestBuilder =
    http("Navigate to Find Your Address Page")
      .get(s"$addressLookupBaseUrl$findYourAddress")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Find your address").exists)

}
