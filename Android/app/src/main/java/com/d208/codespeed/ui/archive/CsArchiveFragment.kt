package com.d208.codespeed.ui.archive

import android.view.View
import android.view.animation.AlphaAnimation
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.navArgs
import androidx.navigation.navGraphViewModels
import androidx.viewpager2.widget.ViewPager2
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentCsArchiveBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.LoadingDialogFragment
import com.d208.codespeed.ui.base.SwipeDialogFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "CsArchiveFragment_코드스피드"
class CsArchiveFragment : BaseFragment<FragmentCsArchiveBinding, CsArchiveViewModel>() {
    override val layoutResourceId = R.layout.fragment_cs_archive
    override val viewModel: CsArchiveViewModel by navGraphViewModels(R.id.csArchiveGraph) {
        defaultViewModelProviderFactory
    }

    val args: CsArchiveFragmentArgs by navArgs()

    private lateinit var csArchiveViewPagerAdapter: CsArchiveViewPagerAdapter
    private var csData = mutableListOf(
        CsArchiveContent("HTTP의 GET과 POST를 비교해서 설명하세요", "HTTP Request Message에 데이터가 담겨지는 방식에 차이가 있다. GET 방식은 Header의 url에, POST 방식은 Body에 담겨서 전송된다. 따라서 GET 방식은 POST 방식보다 데이터의 크기가 제한적이고, 보안적인 측면에서 적절하지 않다."),
        CsArchiveContent("TCP와 UDP의 차이점을 설명하세요", "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다. TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."),
        CsArchiveContent("HTTP와 HTTPS의 차이점을 설명하세요", "HTTP는 인터넷 상에서 클라이언트와 서버가 자원을 주고 받을 때 쓰는 통신 규약으로 텍스트를 교환한다. HTTP는 평문 통신이기 때문에 도청 등 보안상 문제가 있을 수 있다. HTTPS는 정보를 암호화하는 SSL 프로토콜을 사용해 HTTP의 보안 문제를 해결할 수 있는 통신 규약이다."),
        CsArchiveContent("주소창에 naver.com을 치면 일어나는 일을 설명하세요", "사용자가 URL을 입력하면 도메인 네임을 DNS 서버에 검색한다. 그러면 DNS 서버에서 IP 주소를 찾아 URL 정보와 함께 전달해준다. HTTP 프로토콜을 사용해 IP 주소로 HTTP 요청 메시지를 생성하고, TCP 프로토콜을 사용해 해당 IP 주소의 컴퓨터로 전송한다. 도착한 HTTP 요청 메시지는 HTTP 프로토콜을 사용해 웹 페이지 URL 정보로 변환되어 이에 해당하는 웹 페이지 데이터를 검색한다. HTTP 프로토콜을 사용해 검색된 웹 페이지 데이터로 HTTP 응답 메시지를 생성하고, TCP 프로토콜을 사용해 원래 컴퓨터로 전송된다. 도착한 HTTP 응답 메시지는 웹 페이지 데이터로 변환되어 웹 브라우저에 출력된다."),
        CsArchiveContent("쿠키와 세션의 차이점을 설명하세요", "HTTP 프로토콜은 Connectionless, Stateless로 상태 정보를 유지 하지 않아 매 요청마다 인증을 해야한다. 쿠키와 세션은 HTTP 프로토콜에서 상태를 유지하기 위한 기술이다. 쿠키는 클라이언트의 상태 정보를 브라우저에 저장해 만료 시점이 되기 전까지 유지되고, 세션은 웹 브라우저가 서버에 접속해서 종료할 때까지 인증 상태를 유지한다. 쿠키는 클라이언트에 저장하기 때문에 보안에 취약하지만, 세션은 쿠키를 이용해 세션 ID만 저장하고 서버에서 처리하기 때문에 비교적 보안성이 좋다."),
        CsArchiveContent("REST와 REST API, RESTFUL에 대해 설명하세요", "우선 REST란 HTTP URI를 통해 자원을 명시하고, GET, POST, PUT, DELETE, PATCH 등 HTTP Method를 통해 해당 자원에 대한 CRUD 동작을 하는 것을 의미한다. RESPT API는 REST의 원리를 따르는 API로 올바르게 설계하기 위한 규칙이 존재한다. RESTFUL은 REST의 원리를 따르는 시스템으로 REST API의 설계 규칙을 올바르게 지킨 시스템을 RESTFUL하다고 말할 수 있다."),
        CsArchiveContent("DNS와 DNS 서버에 대해 설명하세요", "DNS란 연결되어 있는 도메인 주소와 IP 주소를 저장하고 있어 도메인 주소를 IP주소로 바꿔주거나 IP주소를 도메인 주소로 바꿔주는 시스템이다. DNS에서 이어주는 역할을 하는 서버를 DNS 서버 또는 네임 서버라고 한다. DNS 서버로 인해 클라이언트는 IP주소를 기억할 필요 없이 해당 주소로 웹사이트에 접근할 수 있다."),
        CsArchiveContent("URI와 URL과 URN의 차이점을 설명하세요", "URI는 통합 자원 식별자(Uniform Resource Identifier)로 인터넷에 있는 리소스를 식별하는 문자열이다. URI의 하위 개념으로 URL과 URN이 존재한다. URL은 파일 식별자(Uniform Resource Locator)로 네트워크 상에서 리소스의 위치를 나타내는 것이다. URN은 통합 자원 이름(Uniform Resource Name)으로 리소스에 이름을 부여하는 것이다."),
        CsArchiveContent("OSI 7계층에 대해 설명하세요", "1계층인 물리 계층은 데이터를 전기 신호로 바꿔주는 계층이다. 2계층인 데이터링크 계층은 데이터의 물리적인 전송과 에러 검출, 흐름 제어를 담당하는 계층이다. 3계층인 네트워크 계층은 패킷을 목적지까지 가장 빠른 길로 전송하기 위한 계층이다. 4계층인 전송 계층은 최종 수신 프로세스로 데이터의 전송을 담당하는 계층이다. 5계층인 세션 계층은 컴퓨터끼리 통신을 하기 위해 세션을 만드는 계층이다. 6계층인 표현 계층은 데이터의 형식을 정의하는 계층이다. 마지막으로 7계층인 응용 계층은 사용자와 직접 상호작용하는 응용 프로그램들이 포함된 계층이다."),
        CsArchiveContent("프록시 서버에 대해 설명하세요", "프록시 서버는 클라이언트 대신 다른 네트워크 서비스에 간접적으로 접속할 수 있게 해주는 컴퓨터 시스템이나 응용프로그램이다. 프록시 서버가 필요한 이유는 프록시 서버를 거쳐 명령을 보내면 다른 익명의 사용자로부터 서버의 IP를 숨겨 외부로부터 위험을 막을 수 있다는 보안상 이유와 캐시된 웹페이지가 있으면 프록시 서버에서 바로 클라이언트로 전송할 수 있다는 이유가 있다.")
    )

    private val mSwipeDialog: SwipeDialogFragment by lazy { SwipeDialogFragment() }

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
        initMaxVal()
        initViewPager()

        showSwipeDialog()

        binding.btnCsArchiveFinish.setOnClickListener {
            navigate(CsArchiveFragmentDirections.actionCsArchiveFragmentToCsArchiveFinishFragment())
        }
    }

    private fun showSwipeDialog() {
        CoroutineScope(Main).launch {
            if (!mSwipeDialog.isAdded) mSwipeDialog.show(childFragmentManager, mSwipeDialog.tag)
            delay(2000)
            if (mSwipeDialog.isAdded) mSwipeDialog.dismiss()
        }
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar(args.category, isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initMaxVal() {
        binding.apply {
            lpiCsArchive.max = csData.size
        }
    }

    private fun initViewPager() {
        csArchiveViewPagerAdapter = CsArchiveViewPagerAdapter(requireContext(), csData)

        binding.apply {
            vpCsArchive.adapter = csArchiveViewPagerAdapter
            vpCsArchive.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    lpiCsArchive.progress = position + 1
                    tvCsArchiveProgressCur.text = "${position + 1}"
                    
                    if (position == csData.size - 1) {
                        btnCsArchiveFinish.apply {
                            if (visibility == View.GONE) {
                                visibility = View.VISIBLE
                                animation = AlphaAnimation(0f, 1f).apply {
                                    duration = 300
                                }
                            }
                        }
                    } else {
                        btnCsArchiveFinish.apply {
                            if (visibility == View.VISIBLE) {
                                visibility = View.GONE
                            }
                        }
                    }
                }
            })
        }
    }
}