import React, {FC, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {connect} from "react-redux";
import './GeoPoints.css'
import ListGeoPoints from "./ListGeoPoints/ListGeoPoints";
import {Badge, Button, Collapse, List, ListItem, ListItemIcon, TextField} from "@material-ui/core";
import {MdAccountCircle, MdExplore, MdKeyboardArrowDown, MdKeyboardArrowRight} from "react-icons/md";
import GeneralServices from "../../services/GeneralServices.json";
import {FaHome} from "react-icons/fa";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

const GeoPoints : FC<IProps> = (props) => {

    const [collapseRock, setCollapseRock] = useState<boolean>(true)
    const [collapseDinosaur, setCollapseDinosaur] = useState<boolean>(true)
    const [collapseConstruction, setCollapseConstruction] = useState<boolean>(false)
    const [collapseFossil, setCollapseFossil] = useState<boolean>(false)
    const [collapseMineral, setCollapseMineral] = useState<boolean>(false)

    const [pageRock, setPageRock] = useState<number>(0)
    const [pageDinosaur, setPageDinosaur] = useState<number>(0)
    const [pageConstruction, setPageConstruction] = useState<number>(0)
    const [pageFossil, setPageFossil] = useState<number>(0)
    const [pageMineral, setPageMineral] = useState<number>(0)


  return (
    <div className='geopoints-wrapper'>

        <div className='geopoints-title-wrapper'>
            <p className='geopoints-welcome-wrapper'>Bem Vindo aos GeoPontos!</p>
            <Button className='button-new-wrapper'>Criar GeoPonto</Button>
        </div>

            <List className='geopoints-list-wrapper'>
            <ListItem button onClick={() => setCollapseRock(!collapseRock)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseRock ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Formações Rochosas</span>
            </ListItem>
            <Collapse in={collapseRock} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'ROCK'} by={'type'} order={''} page={0} {...props} />
                </div>
            </Collapse>


            <ListItem button onClick={() => setCollapseDinosaur(!collapseDinosaur)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseDinosaur ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Fosseis de Dinossauros</span>
            </ListItem>
            <Collapse in={collapseDinosaur} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'DINOSAUR'} by={'type'} order={''} page={0} {...props} />
                </div>
            </Collapse>

            <ListItem button onClick={() => setCollapseConstruction(!collapseConstruction)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseConstruction ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Construções Rochosas</span>
            </ListItem>
            <Collapse in={collapseConstruction} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'CONSTRUCTION'} by={'type'} order={''} page={0} {...props} />
                </div>
            </Collapse>

            <ListItem button onClick={() => setCollapseFossil(!collapseFossil)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseFossil ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Fosseis</span>
            </ListItem>
            <Collapse in={collapseFossil} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'FOSSIL'} by={'type'} order={''} page={0} {...props} />
                </div>
            </Collapse>

            <ListItem button onClick={() => setCollapseMineral(!collapseMineral)}>
                <ListItemIcon className='geopoints-item-icon'>
                    {collapseMineral ?
                        <MdKeyboardArrowDown/>
                        :
                        <MdKeyboardArrowRight/>
                    }
                </ListItemIcon>
                <span className='geopoints-item-text'>Mineral</span>
            </ListItem>
            <Collapse in={collapseMineral} timeout="auto" unmountOnExit>
                <div className='geopoint-collapse-wrapper'>
                <ListGeoPoints value={'MINERAL'} by={'type'} order={''} page={0} {...props} />
                </div>
            </Collapse>



        </List>


    </div>
  );
}

export default connect(stateToProps, dispatchToProps)(GeoPoints)
