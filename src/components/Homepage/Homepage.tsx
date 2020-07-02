import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import './Homepage.css'
import {Animated} from 'react-animated-css'
import pegadasEspichel from "../../assets/pegadasEspichel.jpg"
import CaboSardao from "../../assets/CaboSardao.jpg"
import arrabida from "../../assets/arrabida.jpg"
import pedraParideira from "../../assets/pedraParideira.jpg"
import douro from "../../assets/douro.jpg"
import {MdKeyboardArrowLeft, MdKeyboardArrowRight} from "react-icons/all";


export interface ISlides {
    indicator: boolean;
    interval: number;
    controls: boolean;
    fade: boolean;
    loop: boolean;
}


interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage: FC<IProps> = (props) => {

    let timeoutId : NodeJS.Timeout | null = null
    const imgs = [arrabida, CaboSardao, pegadasEspichel, pedraParideira, douro]
    const [index, setIndex] = useState<number>(0)
    const [visible, setVisible] = useState<boolean>(true)
    const [selected, setSelected] = useState<number>(-1)

    const leftClick = () => {
        setSelected((index + imgs.length - 1) % imgs.length)
        setVisible(false)
    }

    const rightClick = () => {
        if(timeoutId)
            clearTimeout(timeoutId)
        setSelected((index + 1) % imgs.length)
        setVisible(false)
    }

    const swap = () => {
        setIndex(selected)
        setVisible(true)
    }

    const select = (index: number) => {
        setSelected(index)
        setVisible(false)
    }

    useEffect(() => {
        setSelected(-1)
        timeoutId = setTimeout(() => {
            setSelected((index + 1) % imgs.length)
            setVisible(false)
        }, 6000)
    }, [index])

    useEffect(() => {
        if (selected !== -1)
            setTimeout(() => swap(), 1000)
    }, [selected])

    return (
        <Animated className='wallpaper-wrapper' animationIn="fadeIn" animationInDuration={1000}
                  animationOutDuration={1000} animationOut="fadeOut" isVisible={visible}>
            <div style={{width: '100%', height: '100%'}}>
                <img src={imgs[index]} style={{width: '100%', height: '100%'}}/>
                <span onClick={leftClick} className='left-arrow-wrapper'><MdKeyboardArrowLeft/></span>
                <span onClick={rightClick} className='right-arrow-wrapper'><MdKeyboardArrowRight/></span>
                <span className='img-title-wrapper'>{props.idiom.homepage.slideTitle[index]}</span>
                <span className='img-description-wrapper'>{props.idiom.homepage.slideText[index]}</span>
                <div className='flex-wrapper'>
                    {imgs.map((img, i) => <div onClick={() => select(index)}/>)}
                </div>
            </div>
        </Animated>
    )
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
